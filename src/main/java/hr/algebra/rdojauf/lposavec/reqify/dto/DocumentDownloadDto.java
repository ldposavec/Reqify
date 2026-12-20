package hr.algebra.rdojauf.lposavec.reqify.dto;

public record DocumentDownloadDto(String fileName, String mimeType, byte[] content) {}
