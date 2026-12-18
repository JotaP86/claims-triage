package dev.jotap86.claimstriage.llm;

public interface LlmClient {

    LlmResult analyze(String claimText);

    /** Nombre del proveedor, se guarda junto al análisis. */
    String name();
}
