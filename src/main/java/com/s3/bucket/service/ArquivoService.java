package com.s3.bucket.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArquivoService {

    private final S3Client s3Client;

    // Nome do bucket vindo do application.properties (evita hardcode no código)
    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    public ArquivoService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    // CREATE - upload de um arquivo
    public String uploadArquivo(MultipartFile file) {
        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(file.getOriginalFilename())
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));

            return file.getOriginalFilename();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo enviado: " + e.getMessage(), e);
        }
    }

    // READ - baixar um arquivo (retorna os bytes)
    public byte[] baixarArquivo(String key) {
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            ResponseInputStream<GetObjectResponse> response = s3Client.getObject(request);
            return response.readAllBytes();
        } catch (NoSuchKeyException e) {
            throw new IllegalArgumentException("Arquivo não encontrado: " + key);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo do S3: " + e.getMessage(), e);
        }
    }

    // LIST - listar todos os arquivos do bucket
    public List<String> listarArquivos() {
        ListObjectsV2Request request = ListObjectsV2Request.builder()
                .bucket(bucketName)
                .build();

        ListObjectsV2Response response = s3Client.listObjectsV2(request);

        return response.contents().stream()
                .map(S3Object::key)
                .collect(Collectors.toList());
    }

    // DELETE - remover um arquivo
    public void deletarArquivo(String key) {
        DeleteObjectRequest request = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        s3Client.deleteObject(request);
    }
}