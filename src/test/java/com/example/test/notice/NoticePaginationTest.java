package com.example.test.notice;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.taglibs.standard.tag.rt.core.ParamTag;
import org.apache.taglibs.standard.tag.rt.core.UrlTag;
import org.junit.Test;
import org.springframework.mock.web.MockPageContext;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class NoticePaginationTest {
    @Test public void allNavigationLinksUseTheEncodedFilters() throws Exception {
        String jsp = Files.readString(Path.of("src/main/webapp/WEB-INF/views/notice/list.jsp"));
        assertTrue(jsp.contains("<c:url var=\"noticeFilters\" value=\"/notice/list\">"));
        assertTrue(jsp.contains("<c:param name=\"tab\" value=\"${tab}\""));
        assertTrue(jsp.contains("<c:param name=\"category\" value=\"${param.category}\""));
        assertTrue(jsp.contains("<c:param name=\"search\" value=\"${param.search}\""));
        for (String page : List.of("1", "${currentPage - 1}", "${i}", "${currentPage + 1}", "${totalPages}")) {
            assertTrue(page, jsp.contains("href=\"<c:out value='${noticeFilters}'/>&amp;page=" + page + "\""));
        }
    }

    @Test public void plusSignsAndSeparatorsSurviveNavigation() throws Exception {
        MockPageContext page = new MockPageContext();
        page.getResponse().setCharacterEncoding("UTF-8");
        UrlTag url = new UrlTag();
        url.setPageContext(page);
        url.setVar("filters");
        url.setValue("/notice/list");
        url.doStartTag();
        String search = "C++ & 한글 #자료";
        Map<String, String> filters = Map.of("tab", "files", "category", "학사", "search", search);
        for (var entry : filters.entrySet()) {
            ParamTag param = new ParamTag();
            param.setPageContext(page);
            param.setParent(url);
            param.setName(entry.getKey());
            param.setValue(entry.getValue());
            param.doStartTag();
            param.doEndTag();
        }
        url.doEndTag();
        URI pageTwo = URI.create(page.getAttribute("filters") + "&page=2");
        Map<String, String> query = Arrays.stream(pageTwo.getRawQuery().split("&"))
                .map(pair -> pair.split("=", 2))
                .collect(Collectors.toMap(pair -> pair[0], pair -> URLDecoder.decode(pair[1], StandardCharsets.UTF_8)));
        assertEquals(Map.of("tab", "files", "category", "학사", "search", search, "page", "2"), query);
    }
}
