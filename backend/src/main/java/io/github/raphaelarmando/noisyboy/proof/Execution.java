package io.github.raphaelarmando.noisyboy.proof;

import java.time.Instant;

// Um teste dentro de um relatório. suite é a classe Java ou o arquivo de teste; names, os nomes que o
// identificam (o do método ou, no Vitest, o título e os dos describes); time é a data do relatório.
record Execution(String suite, java.util.List<String> names, TestResult result, Instant time) {
}
