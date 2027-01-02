/*
 * Copyright 2022-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.instancio.test.features.values.text;

import org.instancio.Instancio;
import org.instancio.feed.Feed;
import org.instancio.generator.specs.CsvSpec;
import org.instancio.junit.InstancioExtension;
import org.instancio.test.features.values.AbstractValueSpecTestTemplate;
import org.instancio.test.support.tags.Feature;
import org.instancio.test.support.tags.FeatureTag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@FeatureTag(Feature.VALUE_SPEC)
@ExtendWith(InstancioExtension.class)
class CsvSpecTest extends AbstractValueSpecTestTemplate<String> {

    @Override
    protected CsvSpec spec() {
        return Instancio.gen().text().csv().column("col1", random -> "val1");
    }

    @Test
    void csv() {
        final String result = spec()
                .column("col2", random -> "val2,with,commas")
                .column("col3", random -> 123)
                .column("col4", random -> true)
                .rows(3)
                .delimiter("|")
                .quoteChar('\'')
                .quoteIf(obj -> obj.toString().contains(","))
                .get();

        assertThat(result).isEqualTo(String.format("" +
                "col1|col2|col3|col4%n" +
                "val1|'val2,with,commas'|123|true%n" +
                "val1|'val2,with,commas'|123|true%n" +
                "val1|'val2,with,commas'|123|true"));
    }

    @Test
    void csvFromSpecs() {
        final String result = spec()
                .noHeader()
                .rows(1)
                .column("col2", Instancio.gen().booleans().probability(1))
                .get();

        assertThat(result).isEqualTo("val1,true");
    }

    @ValueSource(strings = {"a,b", "a\rb", "a\nb", "a<br>b", " leading", "trailing\t", ""})
    @ParameterizedTest
    void csvMandatoryQuoting(final String value) {
        final String result = Instancio.gen().text().csv()
                .lineSeparator("<br>")
                .column("value", random -> value)
                .rows(1)
                .get();

        assertThat(result).isEqualTo("value<br>\"" + value + "\"");
    }

    @Test
    void csvEscapesQuotesAndHeaders() {
        final String result = Instancio.gen().text().csv()
                .column("a,b", random -> "\"first")
                .column("c\"d", random -> "a\"\"b")
                .column("plain", random -> "last\"")
                .column("missing", random -> null)
                .rows(1)
                .get();

        assertThat(result).isEqualTo(String.format(
                "\"a,b\",\"c\"\"d\",plain,missing%n\"\"\"first\",\"a\"\"\"\"b\",\"last\"\"\","));
    }

    @Test
    void csvRoundTrip() {
        final String csv = Instancio.gen().text().csv()
                .column("name", random -> "a\"b")
                .column("city", random -> "London, UK")
                .rows(1)
                .get();

        final Feed feed = Instancio.ofFeed(Feed.class)
                .withDataSource(source -> source.ofString(csv))
                .create();

        assertThat(feed.stringSpec("name").get()).isEqualTo("a\"b");
        assertThat(feed.stringSpec("city").get()).isEqualTo("London, UK");
    }

    @Test
    void csvCustomQuoteCharDoesNotQuotePlainValues() {
        final String result = Instancio.gen().text().csv()
                .quoteChar('\'')
                .column("user's name", random -> "O'Brien")
                .column("note", random -> "say \"hi\"")
                .rows(1)
                .get();

        assertThat(result).isEqualTo(String.format("'user''s name',note%n'O''Brien',say \"hi\""));
    }

    @Test
    void csvQuoteIfCannotDisableMandatoryQuoting() {
        final String result = Instancio.gen().text().csv()
                .delimiter("||")
                .quoteIf(value -> false)
                .column("one", random -> "a||b")
                .column("two", random -> "a|b")
                .column("three", random -> "")
                .rows(1)
                .get();

        assertThat(result).isEqualTo(String.format("one||two||three%n\"a||b\"||a|b||\"\""));
    }

    @Test
    void csvQuoteIfOverridesQuoteAllAndReceivesOnlyNonNullValues() {
        final List<Object> arguments = new ArrayList<>();
        final String result = spec()
                .column("number", random -> 42)
                .column("missing", random -> null)
                .rows(1)
                .quoteAll()
                .quoteIf(value -> {
                    arguments.add(value);
                    return value instanceof Integer;
                })
                .quoteChar('\'')
                .get();

        assertThat(arguments).containsExactly("val1", 42);
        assertThat(result).isEqualTo(String.format("col1,number,missing%nval1,'42',"));
    }

    @Test
    void csvQuoteAllOverridesQuoteIfAndSkipsHeadersAndNulls() {
        final String result = spec()
                .column("a,b", random -> null)
                .column("number", random -> 42)
                .rows(1)
                .quoteIf(value -> false)
                .quoteAll()
                .get();

        assertThat(result).isEqualTo(String.format("col1,\"a,b\",number%n\"val1\",,\"42\""));
    }
}
