package com.yupi.springbootinit.manager;

import com.yupi.springbootinit.model.entity.ArxivPaper;

import lombok.Data;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.QName;
import org.dom4j.io.SAXReader;
import org.springframework.stereotype.Service;




import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArxivApiClient {
    private static final String ARXIV_API_URL = "http://export.arxiv.org/api/query";

    public String fetchLatestPapers(String category, int maxResults) {
        try {
            String queryUrl = String.format("%s?search_query=cat:%s&sortBy=submittedDate&sortOrder=descending&max_results=%d",
                    ARXIV_API_URL, category, maxResults);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(queryUrl))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

//            return parseXmlResponse(response.body());
            return response.body();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch papers from ArXiv", e);
        }
    }

    private List<ArxivPaper> parseXmlResponse(String xml) throws Exception {
        List<ArxivPaper> papers = new ArrayList<>();
        SAXReader reader = new SAXReader();
        Document document = reader.read(new StringReader(xml));

        // 获取所有entry节点（每篇论文）
        List<Element> entries = document.getRootElement().elements("entry");

        for (Element entry : entries) {
            ArxivPaper paper = new ArxivPaper();

            // 1. 提取基本信息
            paper.setId(entry.elementText("id"));
            paper.setTitle(entry.elementText("title").trim());
            paper.setSummary(entry.elementText("summary").trim());
            paper.setPublished(entry.elementText("published"));
            paper.setUpdated(entry.elementText("updated"));

            // 2. 提取作者列表（逗号分隔）
            List<String> authorList = new ArrayList<>();
            entry.elements("author").forEach(author -> {
                authorList.add(author.elementText("name").trim());
            });
            paper.setAuthors(String.join(", ", authorList)); // 或用 JSON.toJSONString(authorList)

            // 3. 提取链接（HTML和PDF）
            entry.elements("link").forEach(link -> {
                String rel = link.attributeValue("rel");
                if ("alternate".equals(rel)) {
                    paper.setAlternate_link(link.attributeValue("href"));
                } else if ("related".equals(rel) && "application/pdf".equals(link.attributeValue("type"))) {
                    paper.setPdf_link(link.attributeValue("href"));
                }
            });

            // 4. 提取arxiv注释（如果有）
            Element comment = entry.element(QName.get("comment", "http://arxiv.org/schemas/atom"));
            if (comment != null) {
                paper.setComment(comment.getText().trim());
            }

            // 5. 提取分类信息
            // 主分类
            Element primaryCategory = entry.element(QName.get("primary_category", "http://arxiv.org/schemas/atom"));
            if (primaryCategory != null) {
                paper.setPrimary_category(primaryCategory.attributeValue("term"));
            }

            // 所有分类标签（逗号分隔）
            List<String> categoryList = new ArrayList<>();
            entry.elements("category").forEach(category -> {
                categoryList.add(category.attributeValue("term"));
            });
            paper.setCategory(String.join(", ", categoryList)); // 或用 JSON.toJSONString(categoryList)

            papers.add(paper);
        }

        return papers;
    }


    public static void main(String[] args) throws Exception {
        ArxivApiClient client = new ArxivApiClient();
        String responseBody = client.fetchLatestPapers("cs.AI", 1);
        List<ArxivPaper> arxivPapers = client.parseXmlResponse(responseBody);
    }
}