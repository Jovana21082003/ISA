package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.TranscodingJobMessage;

public interface TranscodingPublisherService {

    void publish(TranscodingJobMessage msg);
}