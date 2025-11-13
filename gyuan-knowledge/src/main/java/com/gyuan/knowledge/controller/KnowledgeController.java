package com.gyuan.knowledge.controller;

import com.gyuan.common.core.ApiResult;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("gyuan/knowledge")
public class KnowledgeController {
  private final VectorStore vectorStore;
  public KnowledgeController(VectorStore vectorStore){this.vectorStore=vectorStore;}
  public static class UploadDTO{ public String content; public String filename; }
  @PostMapping("/upload-document")
  public ApiResult<Boolean> upload(@RequestBody UploadDTO dto){ vectorStore.add(List.of(new Document(dto.content))); return ApiResult.ok(true);} 
  @GetMapping("/search-document")
  public ApiResult<List<Document>> search(String q){ return ApiResult.ok(vectorStore.similaritySearch(SearchRequest.query(q))); }
}
