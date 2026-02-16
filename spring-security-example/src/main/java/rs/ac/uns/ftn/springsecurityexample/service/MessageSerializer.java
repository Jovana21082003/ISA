package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.UploadEvent;

public interface MessageSerializer {
    byte[] serialize(UploadEvent event) throws Exception;
    UploadEvent deserialize(byte[] data) throws Exception;
    String getFormatName();
}

