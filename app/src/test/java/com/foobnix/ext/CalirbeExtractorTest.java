package com.foobnix.ext;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CalirbeExtractorTest {

    @Test
    public void preservesRichFormattingTags() {
        String html = "<div><h2>Summary</h2><p>A <b>bold</b> and <i>italic</i> book with "
                + "<a href=\"https://example.com\">a link</a>.</p>"
                + "<ul><li>First</li><li>Second</li></ul>"
                + "<blockquote>A quote</blockquote><hr><p>Line 1<br>Line 2</p></div>";

        String sanitized = CalirbeExtractor.sanitizeOverview(html);

        assertTrue(sanitized.contains("<h2>Summary</h2>"));
        assertTrue(sanitized.contains("<b>bold</b>"));
        assertTrue(sanitized.contains("<i>italic</i>"));
        assertTrue(sanitized.contains("<p>"));
        assertTrue(sanitized.contains("<ul><li>First</li><li>Second</li></ul>"));
        assertTrue(sanitized.contains("<blockquote>A quote</blockquote>"));
        assertTrue(sanitized.contains("<hr>"));
        assertTrue(sanitized.contains("<br>"));
        assertTrue(sanitized.contains("href=\"https://example.com\""));
    }

    @Test
    public void stripsUnsafeTagsAndAttributes() {
        String html = "<p onclick=\"alert(1)\">Hello</p>"
                + "<script>alert('xss')</script>"
                + "<style>body{color:red}</style>"
                + "<img src=\"https://example.com/x.png\">"
                + "<a href=\"javascript:alert(1)\">bad</a>";

        String sanitized = CalirbeExtractor.sanitizeOverview(html);

        assertTrue(sanitized.contains("<p>Hello</p>"));
        assertFalse(sanitized.contains("onclick"));
        assertFalse(sanitized.contains("<script"));
        assertFalse(sanitized.contains("<style"));
        assertFalse(sanitized.contains("<img"));
        assertFalse(sanitized.contains("javascript:"));
    }

    @Test
    public void handlesNullAndPlainText() {
        assertEquals("", CalirbeExtractor.sanitizeOverview(null));
        assertEquals("Plain text summary", CalirbeExtractor.sanitizeOverview("Plain text summary"));
    }
}
