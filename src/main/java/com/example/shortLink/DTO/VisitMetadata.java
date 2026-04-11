package com.example.shortLink.DTO;

import lombok.Builder;
import lombok.Data;

/**
 * @author Gwynliu7
 * @date 2026/4/11&22:02
 */
@Data
@Builder
public class VisitMetadata {
    private String ip;
    private String userAgent;
    private String channel;
}
