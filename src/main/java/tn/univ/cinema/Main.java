package tn.univ.cinema;

import java.io.InputStream;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

public class Main {

    public static void main(String[] args) {

        try {
            // 1. Validation XML avec XSD
            SchemaFactory schemaFactory =
                    SchemaFactory.newInstance(
                            XMLConstants.W3C_XML_SCHEMA_NS_URI);

            Schema schema;

            try (InputStream xsd =
                         Main.class.getResourceAsStream("/cinema.xsd")) {

                if (xsd == null) {
                    throw new Exception("Fichier cinema.xsd introuvable");
                }

                schema = schemaFactory.newSchema(
                        new javax.xml.transform.stream.StreamSource(xsd));
            }

            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

            factory.setNamespaceAware(true);
            factory.setSchema(schema);

            Document document;

            try (InputStream xml =
                         Main.class.getResourceAsStream("/cinema.xml")) {

                if (xml == null) {
                    throw new Exception("Fichier cinema.xml introuvable");
                }

                DocumentBuilder builder = factory.newDocumentBuilder();
                document = builder.parse(xml);
            }

            System.out.println("=== VALIDATION XML/XSD ===");
            System.out.println("Le fichier XML est valide !");

            // 2. Interrogation XPath
            XPath xpath = XPathFactory.newInstance().newXPath();

            System.out.println("\n=== TITRES DES FILMS ===");
            afficherResultats(
                    document, xpath, "//film/titre");

            System.out.println("\n=== SPECTATEURS ACTIFS ===");
            afficherResultats(
                    document, xpath,
                    "//spectateur[@actif='true']/nom");

            System.out.println("\n=== SEANCES DANS LA SALLE 1 ===");
            afficherResultats(
                    document, xpath,
                    "//seance[@salle='1']");

        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void afficherResultats(
            Document document, XPath xpath, String expression)
            throws Exception {

        NodeList nodes = (NodeList) xpath.evaluate(
                expression, document, XPathConstants.NODESET);

        if (nodes.getLength() == 0) {
            System.out.println("Aucun résultat.");
        }

        for (int i = 0; i < nodes.getLength(); i++) {
            System.out.println(
                    nodes.item(i).getTextContent().trim());
        }
    }
}
