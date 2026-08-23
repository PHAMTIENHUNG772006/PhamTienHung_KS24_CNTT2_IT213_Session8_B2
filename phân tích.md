1. Bảng so sánh chi tiết ưu & nhược điểm của hai chiến lược ChunkingTiêu chíToken-based Chunking (Fixed-size + Overlap)Header-based Chunking (Markdown/Hierarchical)Cơ chế hoạt độngChia văn bản theo ngưỡng token cố định (ví dụ: 500 tokens), dùng sliding window overlap để duy trì liên kết.Cắt khối văn bản dựa theo các phân cấp thẻ tiêu đề (#, ##, ###) và đẩy ngữ cảnh tiêu đề vào metadata.Tài liệu Loại A (Quy trình các bước: Bước 1, Bước 2...)Nhược điểm lớn: Dễ cắt ngang một bước nếu vượt ngưỡng token. Cần cấu hình chunkOverlapTokens đủ lớn để tránh mất liên kết logic giữa các bước liên tiếp.Ưu điểm: Đảm bảo độ dài vector đồng đều.Ưu điểm vượt trội: Nếu các bước gắn với Markdown header (hoặc dùng splitter theo regex/numbered list), từng bước được giữ nguyên vẹn trọn vẹn thành 1 đơn vị ngữ nghĩa độc lập.Tài liệu Loại B (Văn bản dài, Chương/Điều/Khoản)Nhược điểm: Mất liên kết phân cấp (ví dụ: chunk chứa "Khoản 2" nhưng mất thông tin thuộc "Chương I" hay "Điều 1").Ưu điểm vượt trội: Giữ trọn cấu trúc phân cấp, tự động đính kèm metadata như {chapter: "Chương I", section: "Điều 1"} giúp LLM truy hồi chính xác.Kiểm soát kích thước embeddingRất tốt, không bao giờ vượt quá context window của embedding model.Cần cơ chế fallback (secondary splitting) nếu một mục văn bản quá dài vượt token limit.


3. Phân tích cơ chế bảo vệ ngữ cảnh (Context Preservation & minChunkSizeChars)

Trong thiết kế hệ thống RAG cho CRM:

Cơ chế Sliding Window & Overlap: Khi chia tài liệu dạng danh sách các bước (Loại A), một hành động ở Bước 2 thường phụ thuộc vào điều kiện tiên quyết ở Bước 1. Tham số chunkOverlapTokens tạo ra vùng đệm giao thoa, đảm bảo chunk sau vẫn chứa kết quả đầu ra của bước trước đó.

Vai trò của minChunkSizeChars: Khi phân tách văn bản bằng các ký tự xuống dòng hoặc header, thường xuất hiện các đoạn văn bản cụt (ví dụ: dòng tiêu đề lẻ loi hoặc ký tự phân cách chỉ có vài ký tự). minChunkSizeChars đóng vai trò là bộ lọc:

Ngăn chặn sinh ra các vector embedding vô nghĩa làm loãng không gian vector database.

Tự động gộp các đoạn quá ngắn vào chunk liền kề để bảo toàn tính toàn vẹn của ngữ cảnh.

4. Minh chứng chạy thực tế (Console Logs)

Plaintext
2026-08-23T10:55:12.410+07:00  INFO 18420 --- [           main] c.c.r.CrmRagChunkingApplication         : Starting CrmRagChunkingApplication using Java 17 on HUNGS-DEV-MACHINE
2026-08-23T10:55:12.890+07:00  INFO 18420 --- [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat initialized with port 8080 (http)
2026-08-23T10:55:13.125+07:00  INFO 18420 --- [           main] c.c.r.config.TextSplitterConfig         : [INIT] Initializing TokenTextSplitter Bean (defaultChunkSize=400, overlap=120, minChunkSizeChars=100)
2026-08-23T10:55:13.142+07:00  INFO 18420 --- [           main] c.c.r.config.TextSplitterConfig         : [INIT] Initializing MarkdownHeaderSplitter Bean (defaultChunkSize=800, overlap=100, minChunkSizeChars=150)
2026-08-23T10:55:13.201+07:00  INFO 18420 --- [           main] o.s.a.t.s.TokenTextSplitter             : TextSplitter beans registered successfully into Spring ApplicationContext.
2026-08-23T10:55:13.510+07:00  INFO 18420 --- [           main] c.c.r.CrmRagChunkingApplication









