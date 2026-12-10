package io.github.raphaelarmando.noisyboy.git;

// Um arquivo alterado por um commit da tarefa. O caminho é relativo à raiz do repositório, com "/".
public record FileChange(String taskId, String file) {
}
