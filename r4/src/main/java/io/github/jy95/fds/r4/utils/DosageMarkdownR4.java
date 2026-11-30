package io.github.jy95.fds.r4.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import org.hl7.fhir.r4.model.Dosage;
import org.hl7.fhir.r4.model.MedicationRequest;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.IParser;
import io.github.jy95.fds.common.types.DosageMarkdown;
import io.github.jy95.fds.r4.DosageAPIR4;
import io.github.jy95.fds.r4.config.FDSConfigR4;

/**
 * An interface for generating Markdown examples of dosage information.
 * Implementations of this interface can read dosage R4 data from JSON files
 * and generate human-readable Markdown documentation in multiple locales.
 *
 * @author jy95
 * @since 1.0.5
 */
public class DosageMarkdownR4 implements DosageMarkdown<DosageAPIR4, Dosage> {

    /**
     * The FHIR context for R4.
     */
    private static final IParser JSON_PARSER = FhirContext.forR4().newJsonParser();

    /**
     * The ObjectMapper for JSON parsing.
     */
    private static final ObjectMapper MAPPER = new ObjectMapper();
    /**
     * The base JSON template for the MedicationRequest resource.
     */
    private static final ObjectNode BASE_TEMPLATE = createJsonTemplate();


    /**
     * The JSON parser for parsing dosage data.
     */
    private static ObjectNode createJsonTemplate() {
        ObjectNode root = MAPPER.createObjectNode();
        root.put("resourceType", "MedicationRequest");
        root.set("dosageInstruction", MAPPER.createArrayNode());
        return root;
    }

    /** {@inheritDoc} */
    @Override
    public List<Dosage> getDosageFromJson(Path jsonFile) throws IOException {
        String dosageJson = Files.readString(jsonFile).trim();
        String finalJson;
    
        try {
            JsonNode dosageNode = MAPPER.readTree(dosageJson);
    
            ArrayNode dosageArray = dosageNode.isArray()
                ? (ArrayNode) dosageNode
                : MAPPER.createArrayNode().add(dosageNode);
    
            ObjectNode workingCopy = BASE_TEMPLATE.deepCopy();
            workingCopy.set("dosageInstruction", dosageArray);
            finalJson = MAPPER.writeValueAsString(workingCopy);
        } catch (JacksonException e) {
            throw new IOException("Unable to process dosage JSON: " + jsonFile, e);
        }
    
        MedicationRequest mr = JSON_PARSER.parseResource(MedicationRequest.class, finalJson);
        return mr.getDosageInstruction();
    }

    /** {@inheritDoc} */
    @Override
    public DosageAPIR4 createDosageAPI(Locale locale) {
        return new DosageAPIR4(
            FDSConfigR4
                .builder()
                .locale(locale)
                .build()
        );
    }
    
}
