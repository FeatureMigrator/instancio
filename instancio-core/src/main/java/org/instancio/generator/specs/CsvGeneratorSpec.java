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
package org.instancio.generator.specs;

import org.instancio.Instancio;
import org.instancio.documentation.ExperimentalApi;
import org.instancio.generator.Generator;
import org.instancio.generator.GeneratorSpec;

import java.util.function.Predicate;

/**
 * Generator spec for producing CSV.
 *
 * <p>By default, only values that require quoting are quoted. A value
 * always requires quoting if it is an empty string, starts or ends with
 * whitespace, or contains the delimiter, quote character, {@code \r},
 * {@code \n}, or the configured line separator. Each occurrence of the
 * quote character inside a quoted value is doubled. Supply the original
 * values without pre-escaping them.
 *
 * <p>Column names follow the same rules, regardless of {@link #quoteAll()}
 * or {@link #quoteIf(Predicate)}. A {@code null} value is always written
 * as an empty, unquoted field.
 *
 * @since 2.12.0
 */
@ExperimentalApi
public interface CsvGeneratorSpec extends GeneratorSpec<String> {

    /**
     * Specifies the column name and the generator for producing the values.
     *
     * <p>Example:
     * <pre>{@code
     *   DataImport data = Instancio.of(DataImport.class)
     *       .generate(field(DataImport::getCsv), gen -> gen.text().csv()
     *           .column("productCode", random -> random.upperCaseAlphabetic(5))
     *           .column("skuCode", new SkuCodeGenerator())
     *           .column("quantity", random -> random.intRange(1, 100)))
     *      .create();
     * }</pre>
     *
     * @param name      of the column
     * @param generator for generating values
     * @return spec builder
     * @see #column(String, GeneratorSpec)
     * @since 2.12.0
     */
    CsvGeneratorSpec column(String name, Generator<?> generator);

    /**
     * Specifies the column name and the generator spec for producing the values.
     *
     * <p>This method can be used with {@link Instancio#gen()}, for example:
     *
     * <pre>{@code
     *   String csv = Instancio.gen().text().csv()
     *      .column("productCode", Instancio.gen().string().length(5))
     *      .column("quantity", Instancio.gen().ints().range(1, 100))
     *      .get();
     * }</pre>
     *
     * @param name          of the column
     * @param generatorSpec for generating values
     * @return spec builder
     * @see #column(String, Generator)
     * @since 2.12.0
     */
    CsvGeneratorSpec column(String name, GeneratorSpec<?> generatorSpec);

    /**
     * Number of rows to generate.
     *
     * @param rows number of rows to generate
     * @return spec builder
     * @see #rows(int, int)
     * @since 2.12.0
     */
    CsvGeneratorSpec rows(int rows);

    /**
     * A range for the number of rows to generate.
     * A random number of rows within the given range will be generated.
     *
     * @param minRows minimum number of rows (inclusive)
     * @param maxRows maximum number of rows (inclusive)
     * @return spec builder
     * @see #rows(int)
     * @since 2.12.0
     */
    CsvGeneratorSpec rows(int minRows, int maxRows);

    /**
     * Omit CSV header from the output.
     * The default is to include the header.
     *
     * @return spec builder
     * @since 2.12.0
     */
    CsvGeneratorSpec noHeader();

    /**
     * Sets the quote character without changing which values are quoted.
     * The default is a double quote ({@code '"'}).
     *
     * @param quoteChar the quote character, which must not be {@code \r},
     *                  {@code \n}, or part of the delimiter
     * @return spec builder
     * @see #quoteIf(Predicate)
     * @since 6.3.0
     */
    CsvGeneratorSpec quoteChar(char quoteChar);

    /**
     * Quotes all non-null values, overriding any previous
     * {@link #quoteIf(Predicate)}. Header names are still quoted only
     * when required.
     *
     * @return spec builder
     * @since 6.3.0
     */
    CsvGeneratorSpec quoteAll();

    /**
     * Quotes values matching the predicate in addition to those that
     * require quoting. The predicate receives the original generated object
     * and is never called for null values or header names. The last call
     * to {@link #quoteAll()} or {@code quoteIf()} takes precedence.
     *
     * <p>For example, to quote all strings using single quotes:
     *
     * <pre>{@code
     *   String csv = Instancio.gen().text().csv()
     *      .column("firstName", random -> "Alice")
     *      .column("lastName", random -> "O'Brien")
     *      .column("quantity", random -> 3)
     *      .rows(1)
     *      .quoteChar('\'')
     *      .quoteIf(value -> value instanceof String)
     *      .get();
     *
     *   // firstName,lastName,quantity
     *   // 'Alice','O''Brien',3
     * }</pre>
     *
     * @param condition predicate for quoting additional values
     * @return spec builder
     * @see #quoteChar(char)
     * @since 6.3.0
     */
    CsvGeneratorSpec quoteIf(Predicate<Object> condition);

    /**
     * Specifies the delimiter used to separate values.
     * The default delimiter is a comma ({@code ','}).
     *
     * @param delimiter the string used to separate values, which must not
     *                  contain the quote character
     * @return spec builder
     * @since 5.0.0
     */
    CsvGeneratorSpec delimiter(String delimiter);

    /**
     * Specifies the line separator.
     * The default is {@link System#lineSeparator()}.
     *
     * @param lineSeparator for separating rows
     * @return spec builder
     * @since 2.12.0
     */
    CsvGeneratorSpec lineSeparator(String lineSeparator);
}
