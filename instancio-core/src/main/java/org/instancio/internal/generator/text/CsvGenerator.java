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
package org.instancio.internal.generator.text;

import org.instancio.Random;
import org.instancio.generator.Generator;
import org.instancio.generator.GeneratorContext;
import org.instancio.generator.GeneratorSpec;
import org.instancio.generator.specs.CsvSpec;
import org.instancio.internal.ApiValidator;
import org.instancio.internal.generator.AbstractGenerator;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class CsvGenerator extends AbstractGenerator<String> implements CsvSpec {

    private int minRows = 1;
    private int maxRows = 10;
    private boolean includeHeader = true;
    private char quoteChar = '"';
    private Predicate<Object> quoteIf = value -> false;
    private String delimiter = ",";
    private String lineSeparator = System.lineSeparator();
    private final List<Column> columns = new ArrayList<>();

    private static final class Column {
        private final String name;
        private final GeneratorSpec<?> generator;

        private Column(final String name, final GeneratorSpec<?> generator) {
            this.name = name;
            this.generator = generator;
        }
    }

    public CsvGenerator(final GeneratorContext context) {
        super(context);
    }

    @Override
    public String apiMethod() {
        return "csv()";
    }

    @Override
    public CsvGenerator column(final String name, final GeneratorSpec<?> generatorSpec) {
        return column(name, (Generator<?>) generatorSpec);
    }

    @Override
    public CsvGenerator column(final String name, final Generator<?> generator) {
        columns.add(new Column(
                ApiValidator.notNull(name, "column() name must not be null"),
                ApiValidator.notNull(generator, "column() generator must not be null")));
        return this;
    }

    @Override
    public CsvGenerator rows(final int rows) {
        return this.rows(rows, rows);
    }

    @Override
    public CsvGenerator rows(final int min, final int max) {
        ApiValidator.isTrue(min >= 0, "min must not be negative: " + min);
        ApiValidator.isTrue(min <= max, "min must be less than or equal to max: (%s, %s)", min, max);
        this.minRows = min;
        this.maxRows = max;
        return this;
    }

    @Override
    public CsvGenerator noHeader() {
        includeHeader = false;
        return this;
    }

    @Override
    public CsvGenerator quoteChar(final char quoteChar) {
        ApiValidator.isTrue(quoteChar != '\r' && quoteChar != '\n', "quote character must not be a line break");
        this.quoteChar = quoteChar;
        return this;
    }

    @Override
    public CsvGenerator quoteAll() {
        quoteIf = value -> true;
        return this;
    }

    @Override
    public CsvGenerator quoteIf(final Predicate<Object> condition) {
        quoteIf = ApiValidator.notNull(condition, "quoteIf() predicate must not be null");
        return this;
    }

    @Override
    public CsvGenerator delimiter(final String delimiter) {
        this.delimiter = ApiValidator.notNull(delimiter, "delimiter must not be null");
        return this;
    }

    @Override
    public CsvGenerator lineSeparator(final String lineSeparator) {
        this.lineSeparator = ApiValidator.notNull(lineSeparator, "line separator must not be null");
        return this;
    }

    @Override
    public CsvGenerator nullable() {
        super.nullable();
        return this;
    }

    @Override
    protected String tryGenerateNonNull(final Random random) {
        ApiValidator.isTrue(!columns.isEmpty(), "at least 1 column is required to generate CSV");
        ApiValidator.isTrue(delimiter.indexOf(quoteChar) < 0, "quote character must not be part of the delimiter");
        final int rows = random.intRange(minRows, maxRows);
        final int initialSize = rows * columns.size() * 32;
        final StringBuilder sb = new StringBuilder(initialSize);
        final int cols = columns.size();

        if (includeHeader) {
            appendHeader(sb, cols);
        }
        for (int r = 0; r < rows; r++) {
            appendRow(sb, cols, random);
            if (r < rows - 1) {
                sb.append(lineSeparator);
            }
        }
        return sb.toString();
    }

    private void appendRow(final StringBuilder sb, final int cols, final Random random) {
        for (int c = 0; c < cols; c++) {
            final Generator<?> generator = (Generator<?>) columns.get(c).generator;
            appendValue(sb, generator.generate(random));
            if (c < cols - 1) {
                sb.append(delimiter);
            }
        }
    }

    private void appendValue(final StringBuilder sb, @Nullable final Object value) {
        if (value != null) {
            appendField(sb, value.toString(), quoteIf.test(value));
        }
    }

    private void appendHeader(final StringBuilder sb, final int cols) {
        for (int c = 0; c < cols; c++) {
            appendField(sb, columns.get(c).name, false);
            if (c < cols - 1) {
                sb.append(delimiter);
            }
        }
        sb.append(lineSeparator);
    }

    private void appendField(final StringBuilder sb, final String text, final boolean forceQuote) {
        if (!forceQuote && !requiresQuoting(text)) {
            sb.append(text);
            return;
        }

        sb.append(quoteChar);
        for (int i = 0; i < text.length(); i++) {
            final char ch = text.charAt(i);
            if (ch == quoteChar) {
                sb.append(quoteChar);
            }
            sb.append(ch);
        }
        sb.append(quoteChar);
    }

    private boolean requiresQuoting(final String text) {
        return text.isEmpty()
                || Character.isWhitespace(text.charAt(0))
                || Character.isWhitespace(text.charAt(text.length() - 1))
                || text.indexOf(quoteChar) >= 0
                || text.indexOf('\r') >= 0
                || text.indexOf('\n') >= 0
                || (!delimiter.isEmpty() && text.contains(delimiter))
                || (!lineSeparator.isEmpty() && text.contains(lineSeparator));
    }
}
