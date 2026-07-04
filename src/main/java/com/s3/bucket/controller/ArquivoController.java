package com.s3.bucket.controller;

import com.s3.bucket.service.ArquivoService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/arquivos")
public class ArquivoController {

    private final ArquivoService service;

    public ArquivoController(ArquivoService service) {
        this.service = service;
    }

    // CREATE - upload (multipart/form-data, campo "file")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        String key = service.uploadArquivo(file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensagem", "Upload realizado com sucesso", "key", key));
    }

    // READ - download de um arquivo específico
    @GetMapping("/{key}")
    public ResponseEntity<ByteArrayResource> baixar(@PathVariable String key) {
        byte[] dados = service.baixarArquivo(key);
        ByteArrayResource resource = new ByteArrayResource(dados);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + key + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    // LIST - lista todos os arquivos do bucket
    @GetMapping
    public ResponseEntity<List<String>> listar() {
        return ResponseEntity.ok(service.listarArquivos());
    }

    // DELETE - remove um arquivo
    @DeleteMapping("/{key}")
    public ResponseEntity<Void> deletar(@PathVariable String key) {
        service.deletarArquivo(key);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleNotFound(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}