package com.yupi.springbootinit.service.chat;

import com.yupi.springbootinit.model.vo.CitationVO;
import com.yupi.springbootinit.service.chat.longdoc.model.RetrievedChunk;
import com.yupi.springbootinit.service.chat.longdoc.model.ReadingAnswerPayload;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CitationAssembler {

    public List<CitationVO> assemble(List<RetrievedChunk> retrievedChunks, ReadingAnswerPayload payload) {
        List<CitationVO> citations = new ArrayList<>();
        if (payload != null && payload.getCitations() != null) {
            for (ReadingAnswerPayload.CitationCandidate candidate : payload.getCitations()) {
                CitationVO citation = fromCandidate(retrievedChunks, candidate);
                if (citation != null) {
                    citations.add(citation);
                }
            }
        }
        if (!citations.isEmpty()) {
            return citations;
        }
        for (RetrievedChunk retrievedChunk : retrievedChunks) {
            CitationVO citation = new CitationVO();
            citation.setChunkId(retrievedChunk.getChunk().getId());
            citation.setQuote(StringUtils.abbreviate(StringUtils.defaultString(retrievedChunk.getChunk().getText()), 180));
            citation.setReason("retrieval");
            citation.setSectionHeading(retrievedChunk.getSectionHeading());
            citation.setPageNo(retrievedChunk.getChunk().getPageNo());
            citation.setStartOffset(retrievedChunk.getChunk().getStartOffset());
            citation.setEndOffset(retrievedChunk.getChunk().getEndOffset());
            citations.add(citation);
        }
        return citations;
    }

    private CitationVO fromCandidate(List<RetrievedChunk> retrievedChunks, ReadingAnswerPayload.CitationCandidate candidate) {
        if (candidate == null) {
            return null;
        }
        for (RetrievedChunk retrievedChunk : retrievedChunks) {
            if (candidate.getChunkId() != null && candidate.getChunkId().equals(retrievedChunk.getChunk().getId())) {
                CitationVO citation = new CitationVO();
                citation.setChunkId(retrievedChunk.getChunk().getId());
                citation.setQuote(StringUtils.defaultIfBlank(candidate.getQuote(),
                        StringUtils.abbreviate(StringUtils.defaultString(retrievedChunk.getChunk().getText()), 180)));
                citation.setReason(candidate.getReason());
                citation.setSectionHeading(retrievedChunk.getSectionHeading());
                citation.setPageNo(retrievedChunk.getChunk().getPageNo());
                citation.setStartOffset(retrievedChunk.getChunk().getStartOffset());
                citation.setEndOffset(retrievedChunk.getChunk().getEndOffset());
                return citation;
            }
        }
        return null;
    }
}
