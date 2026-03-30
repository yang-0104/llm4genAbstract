package com.yupi.springbootinit.service.chat;

import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.yupi.springbootinit.manager.QwenAI;
import com.yupi.springbootinit.model.entity.AiReadRecord;
import com.yupi.springbootinit.model.entity.ArticleFile;
import com.yupi.springbootinit.model.entity.User;
import com.yupi.springbootinit.model.vo.AiReadRecordVO;
import com.yupi.springbootinit.service.AiReadRecordService;
import com.yupi.springbootinit.service.ArticleFileService;
import com.yupi.springbootinit.service.chat.adapter.QwenChatGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiReadWorkflowServiceTest {

    @Mock
    private AiReadRecordService aiReadRecordService;

    @Mock
    private ArticleFileService articleFileService;

    @Mock
    private DocumentIngestionService documentIngestionService;

    @Mock
    private ConversationSessionService conversationSessionService;

    @Mock
    private ChatPromptFactory chatPromptFactory;

    @Mock
    private QwenChatGateway qwenChatGateway;

    @Mock
    private ModelResolver modelResolver;

    @InjectMocks
    private AiReadWorkflowService aiReadWorkflowService;

    @Test
    void openAiReadShouldCreateSafeEmptySessionWhenHistoryDoesNotExist() {
        User user = new User();
        user.setId(1L);

        ArticleFile articleFile = new ArticleFile();
        articleFile.setId(10L);
        articleFile.setUserId(1L);
        articleFile.setName("paper.pdf");
        articleFile.setFileUrl("/paper.pdf");

        List<Message> cachedMessages = Collections.singletonList(QwenAI.createMessage(Role.SYSTEM, "seed"));

        when(articleFileService.getById(10L)).thenReturn(articleFile);
        when(aiReadRecordService.list(any())).thenReturn(Collections.emptyList());
        when(conversationSessionService.get(anyString())).thenReturn(Optional.of(cachedMessages));
        when(chatPromptFactory.buildAiReadMessages(anyString())).thenReturn(cachedMessages);

        doAnswer(invocation -> {
            AiReadRecord record = invocation.getArgument(0);
            record.setCreateTime(new Date());
            return true;
        }).when(aiReadRecordService).save(any(AiReadRecord.class));

        AiReadRecordVO response = aiReadWorkflowService.openAiRead(10L, user);

        assertNotNull(response.getSessionId());
        assertEquals("paper.pdf", response.getFileTitle());
        assertEquals(0, response.getMessageNum());
        assertTrue(response.getAiReadMessageVOList().isEmpty());
        assertNull(response.getCreateTime());

        ArgumentCaptor<AiReadRecord> anchorCaptor = ArgumentCaptor.forClass(AiReadRecord.class);
        verify(aiReadRecordService).save(anchorCaptor.capture());
        assertEquals(10L, anchorCaptor.getValue().getFileId());
        assertEquals(1L, anchorCaptor.getValue().getUserId());
        assertEquals(response.getSessionId(), anchorCaptor.getValue().getSession_id());
    }
}
