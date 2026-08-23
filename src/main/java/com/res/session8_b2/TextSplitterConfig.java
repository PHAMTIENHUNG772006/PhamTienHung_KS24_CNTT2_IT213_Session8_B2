package com.res.session8_b2;

import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TextSplitterConfig {

    /**
     * Chiến lược 1: Token-based Chunking (Dành cho Tài liệu Loại A - Quy trình các bước)
     * Cấu hình chunkOverlapTokens cao (100-150 tokens) và minChunkLengthToEmbed để
     * đảm bảo ngữ cảnh giữa Bước N và Bước N+1 không bị mất đoạn.
     */
    @Bean(name = "tokenTextSplitter")
    public TokenTextSplitter tokenTextSplitter() {
        return TokenTextSplitter.builder()
                .withDefaultChunkSize(400)          // Kích thước chunk vừa đủ cho 1-2 bước quy trình
                .withMinChunkSizeChars(100)         // Loại bỏ chunk rác quá ngắn
                .withMinChunkLengthToEmbed(10)      // Ngưỡng tối thiểu để vector hóa
                .withMaxNumChunks(500)
                .withChunkOverlapTokens(120)        // Overlap 30% để giữ nguyên vẹn luồng điều kiện các bước
                .withKeepSeparator(true)
                .build();
    }

    /**
     * Chiến lược 2: Header/Markdown-based Chunking (Dành cho Tài liệu Loại B - Quy chế tổ chức)
     * Có thể cấu hình thêm fallback token splitter nếu một chương/điều quá dài.
     */
    @Bean(name = "markdownHeaderSplitter")
    public TokenTextSplitter markdownHeaderSplitter() {
        // Trong Spring AI, cấu hình token splitter phân cấp cho tài liệu lớn
        return TokenTextSplitter.builder()
                .withDefaultChunkSize(800)          // Chunk lớn hơn phù hợp văn bản quy chế
                .withMinChunkSizeChars(150)
                .withChunkOverlapTokens(100)
                .withKeepSeparator(true)
                .build();
    }
}