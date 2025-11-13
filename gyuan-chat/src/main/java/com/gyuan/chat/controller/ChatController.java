package com.gyuan.chat.controller;

import com.gyuan.common.core.ApiResult;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("gyuan/chat")
public class ChatController {
  private final ChatModel chatModel;
  public ChatController(ChatModel chatModel){this.chatModel=chatModel;}
  public static class MessageDTO{ public String content; }
  public static class MessageVO{ public String content; }
  @PostMapping("/send-message")
  public ApiResult<MessageVO> send(@RequestBody MessageDTO dto){ MessageVO vo=new MessageVO(); vo.content = chatModel.call(new Prompt(dto.content)).getResult().getOutput().getContent(); return ApiResult.ok(vo);} 
  @GetMapping("/get-model-list")
  public ApiResult<String[]> models(){ return ApiResult.ok(new String[]{"deepseek-r1","qwen-turbo"}); }
}
