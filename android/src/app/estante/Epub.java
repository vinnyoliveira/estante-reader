package app.estante;

import org.json.JSONArray;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Leitor de EPUB: container.xml -> OPF -> spine -> texto dos capítulos. */
public final class Epub {

    private static final int MAX_CHAPTERS = 80;
    private static final int MAX_TEXT = 400_000;
    private static final int MAX_PARA = 3000;

    private Epub() {}

    public static JSONObject parse(File zip) throws Exception {
        ZipFile zf = new ZipFile(zip);
        try {
            String container = read(zf, "META-INF/container.xml");
            if (container == null) throw new IllegalStateException("container.xml ausente");
            Document cdoc = xml(container);
            String opfPath = null;
            NodeList roots = cdoc.getElementsByTagName("rootfile");
            for (int i = 0; i < roots.getLength() && opfPath == null; i++) {
                String full = roots.item(i).getAttributes().getNamedItem("full-path") != null
                        ? roots.item(i).getAttributes().getNamedItem("full-path").getNodeValue() : null;
                if (full != null) opfPath = full;
            }
            if (opfPath == null) throw new IllegalStateException("rootfile ausente");

            String opf = read(zf, opfPath);
            if (opf == null) throw new IllegalStateException("OPF ausente");
            Document odoc = xml(opf);

            String base = opfPath.contains("/") ? opfPath.substring(0, opfPath.lastIndexOf('/') + 1) : "";

            JSONObject out = new JSONObject();
            out.put("id", System.currentTimeMillis());
            out.put("title", firstText(odoc, "dc:title", "title"));
            out.put("author", firstText(odoc, "dc:creator", "creator"));
            out.put("lang", firstText(odoc, "dc:language", "language"));
            out.put("desc", firstText(odoc, "dc:description", "description"));

            Map<String, String> manifest = new HashMap<>();
            NodeList items = odoc.getElementsByTagName("item");
            for (int i = 0; i < items.getLength(); i++) {
                Element e = (Element) items.item(i);
                String id = e.getAttribute("id");
                String href = e.getAttribute("href");
                if (id != null && href != null && !href.isEmpty()) manifest.put(id, base + href);
            }

            List<String> order = new ArrayList<>();
            NodeList refs = odoc.getElementsByTagName("itemref");
            for (int i = 0; i < refs.getLength(); i++) {
                String idref = ((Element) refs.item(i)).getAttribute("idref");
                if (manifest.containsKey(idref)) order.add(manifest.get(idref));
            }
            if (order.isEmpty()) order.addAll(manifest.values());

            JSONArray chapters = new JSONArray();
            int chars = 0;
            for (String path : order) {
                if (chapters.length() >= MAX_CHAPTERS || chars >= MAX_TEXT) break;
                String html = read(zf, path);
                if (html == null) continue;
                String title = titleOf(html);
                List<String> paras = paragraphs(html);
                if (paras.isEmpty()) continue;
                for (String p : paras) chars += p.length();
                JSONObject ch = new JSONObject();
                ch.put("title", title);
                JSONArray text = new JSONArray();
                for (String p : paras) text.put(p);
                ch.put("text", text);
                chapters.put(ch);
            }
            out.put("chapters", chapters);
            if (chapters.length() == 0) throw new IllegalStateException("sem capítulos");

            int h = Math.abs(out.getString("title").hashCode());
            String[][] palettes = {
                {"#2A2050", "#5B3F8E"}, {"#0F4A44", "#2E8A7E"}, {"#8A3A22", "#C9663C"},
                {"#1F4A48", "#37827A"}, {"#5A4A1E", "#A98A34"}, {"#2A2A34", "#5B5B6E"}
            };
            String[] pal = palettes[h % palettes.length];
            out.put("c1", pal[0]);
            out.put("c2", pal[1]);
            return out;
        } finally {
            try { zf.close(); } catch (Exception ignored) {}
        }
    }

    private static String read(ZipFile zf, String path) {
        ZipEntry e = zf.getEntry(path);
        if (e == null) e = zf.getEntry(path.startsWith("/") ? path.substring(1) : path);
        if (e == null) return null;
        try (InputStream is = zf.getInputStream(e)) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
            return new String(bos.toByteArray(), Charset.forName("UTF-8"));
        } catch (Exception ex) {
            return null;
        }
    }

    private static Document xml(String s) throws Exception {
        javax.xml.parsers.DocumentBuilderFactory f = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(false);
        f.setValidating(false);
        try { f.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false); } catch (Exception ignored) {}
        return f.newDocumentBuilder().parse(new java.io.ByteArrayInputStream(s.getBytes("UTF-8")));
    }

    private static String firstText(Document doc, String... tags) {
        for (String tag : tags) {
            NodeList l = doc.getElementsByTagName(tag);
            if (l.getLength() > 0) {
                String t = l.item(0).getTextContent();
                if (t != null && !t.trim().isEmpty()) return t.trim();
            }
        }
        return "";
    }

    private static String titleOf(String html) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("<h[1-3][^>]*>(.*?)</h[1-3]>", java.util.regex.Pattern.DOTALL).matcher(html);
        if (m.find()) return decode(m.group(1).replaceAll("<[^>]+>", "")).trim();
        m = java.util.regex.Pattern.compile("<title[^>]*>(.*?)</title>", java.util.regex.Pattern.DOTALL).matcher(html);
        if (m.find()) return decode(m.group(1).replaceAll("<[^>]+>", "")).trim();
        return "Capítulo";
    }

    /** Texto do XHTML em parágrafos, sem HTML. */
    private static List<String> paragraphs(String html) {
        String s = html;
        s = s.replaceAll("(?is)<script.*?</script>", " ");
        s = s.replaceAll("(?is)<style.*?</style>", " ");
        s = s.replaceAll("(?i)<br\\s*/?>", "\n");
        s = s.replaceAll("(?i)</(p|div|h[1-6]|li|tr|blockquote)>", "\n\n");
        s = s.replaceAll("<[^>]+>", " ");
        s = decode(s);
        List<String> out = new ArrayList<>();
        for (String raw : s.split("\\n\\s*\\n")) {
            String p = raw.replaceAll("[\\s\\u00a0]+", " ").trim();
            if (p.isEmpty()) continue;
            if (p.length() > MAX_PARA) p = p.substring(0, MAX_PARA);
            out.add(p);
        }
        return out;
    }

    private static String decode(String s) {
        final String A = String.valueOf((char) 38); // &
        s = s.replace(A + "nbsp;", " ")
                .replace(A + "quot;", "\"")
                .replace(A + "apos;", "'")
                .replace(A + "lt;", "<")
                .replace(A + "gt;", ">")
                .replace(A + "amp;", "&");
        // Java 8: replaceAll(lambda) nao existe, entao resolve entidades numericas na mao
        s = numerics(s, A + "#(\\d+);", 10);
        return numerics(s, A + "#x([0-9a-fA-F]+);", 16);
    }

    private static String numerics(String s, String regex, int radix) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(regex).matcher(s);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            int cp = Integer.parseInt(m.group(1), radix);
            m.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(new String(Character.toChars(cp))));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
