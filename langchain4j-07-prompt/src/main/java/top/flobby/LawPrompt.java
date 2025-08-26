package top.flobby;

import dev.langchain4j.model.input.structured.StructuredPrompt;
import lombok.Data;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description :
 * @create : 2025-08-26 14:42
 **/

@Data
@StructuredPrompt("请回答以下法律问题：{{question}}, 字数控制在 {{length}} 以内")
public class LawPrompt {
    private String question;
    private int length;
}
