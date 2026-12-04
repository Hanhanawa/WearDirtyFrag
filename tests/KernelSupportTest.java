/*
 * Copyright (C) 2026 The DirtyFrag Contributors
 * SPDX-License-Identifier: GPL-2.0-only
 */
package cc.star0.wear.dirtyfrag;

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public final class KernelSupportTest {
    private static final String RELEASE = "5.15.137-android14-11-maybe-dirty";
    private static final String VERSION = "#1 SMP PREEMPT Thu Jan 1 00:00:00 UTC 1970";
    private static int checks;

    public static void main(String[] args) throws Exception {
        List<String> listed = readSupportedKernels(Path.of(args[0]));
        expect(KernelSupport.SUPPORTED, RELEASE, VERSION, listed);
        expect(KernelSupport.UNVERIFIED, "5.15.138-android14-11-maybe-dirty", VERSION, listed);
        expect(KernelSupport.UNVERIFIED, RELEASE, VERSION + " changed", listed);
        expect(KernelSupport.UNVERIFIED, RELEASE, VERSION, Collections.emptyList());
        expect(KernelSupport.UNVERIFIED, RELEASE, VERSION, Arrays.asList("# comment", "invalid"));
        expect(KernelSupport.SUPPORTED, RELEASE, VERSION, Collections.singletonList(
                "Linux another-host " + RELEASE + " " + VERSION + " aarch64"));

        String wrongKmi = "5.15.137-android15-11-maybe-dirty";
        expect(KernelSupport.UNSUPPORTED_KMI, wrongKmi, VERSION, Collections.singletonList(
                "Linux localhost " + wrongKmi + " " + VERSION + " armv8l Toybox"));
        expect(KernelSupport.UNSUPPORTED_KMI, "5.4.0-android11-1", VERSION, listed);
        expect(KernelSupport.UNSUPPORTED_KMI, "5.15.137", VERSION, listed);
        expect(KernelSupport.UNSUPPORTED_KMI, "not-a-release", VERSION, listed);
        expect(KernelSupport.UNSUPPORTED_KMI, null, VERSION, listed);

        try (DirectoryStream<Path> modules = Files.newDirectoryStream(Path.of(args[1]), "dfroot-*.ko")) {
            int count = 0;
            for (Path module : modules) {
                String name = module.getFileName().toString();
                String kmi = name.substring("dfroot-".length(), name.length() - ".ko".length());
                String[] fields = kmi.split("-", 2);
                expect(KernelSupport.UNVERIFIED, fields[1] + ".0-" + fields[0] + "-test",
                        VERSION, Collections.emptyList());
                count++;
            }
            if (count != 8) throw new AssertionError("Expected all 8 shipped KMI modules, got " + count);
        }
        System.out.println("Kernel support tests passed: " + checks + " checks");
    }

    private static List<String> readSupportedKernels(Path resourcePath) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Element resources = factory.newDocumentBuilder().parse(resourcePath.toFile()).getDocumentElement();
        if (!"resources".equals(resources.getTagName())) {
            throw new AssertionError("Expected Android resources root element");
        }
        NodeList arrays = resources.getElementsByTagName("string-array");
        if (arrays.getLength() != 1) {
            throw new AssertionError("Expected one supported kernel string array");
        }
        Element array = (Element) arrays.item(0);
        if (!"supported_kernels".equals(array.getAttribute("name")) ||
                !"false".equals(array.getAttribute("translatable"))) {
            throw new AssertionError("Expected non-translatable supported_kernels string array");
        }
        NodeList items = array.getElementsByTagName("item");
        List<String> listed = new ArrayList<>();
        for (int i = 0; i < items.getLength(); i++) {
            listed.add(items.item(i).getTextContent().trim());
        }
        return listed;
    }

    private static void expect(KernelSupport expected, String release, String version,
                               Iterable<String> listed) {
        KernelSupport actual = KernelSupport.detect(release, version, listed);
        if (actual != expected) {
            throw new AssertionError(release + " / " + version + ": expected " + expected + ", got " + actual);
        }
        checks++;
    }
}
