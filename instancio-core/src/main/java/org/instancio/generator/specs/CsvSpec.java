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

import org.instancio.documentation.ExperimentalApi;
import org.instancio.generator.Generator;
import org.instancio.generator.GeneratorSpec;
import org.instancio.generator.ValueSpec;

import java.util.function.Predicate;

/**
 * Spec for generating CSV.
 *
 * <p>For example, to quote all non-null values using double quotes:
 *
 * <pre>{@code
 *   String csv = Instancio.gen().text().csv()
 *       .column("name", random -> "Alice")
 *       .column("quantity", random -> 3)
 *       .rows(1)
 *       .quoteAll()
 *       .get();
 *
 *   // name,quantity
 *   // "Alice","3"
 * }</pre>
 *
 * @see CsvGeneratorSpec
 * @since 2.12.0
 */
@ExperimentalApi
public interface CsvSpec extends CsvGeneratorSpec, ValueSpec<String> {

    /**
     * {@inheritDoc}
     */
    @Override
    CsvSpec column(String name, Generator<?> generator);

    /**
     * {@inheritDoc}
     */
    @Override
    CsvSpec column(String name, GeneratorSpec<?> generatorSpec);

    /**
     * {@inheritDoc}
     */
    @Override
    CsvSpec rows(int rows);

    /**
     * {@inheritDoc}
     */
    @Override
    CsvSpec rows(int minRows, int maxRows);

    /**
     * {@inheritDoc}
     */
    @Override
    CsvSpec noHeader();

    /**
     * {@inheritDoc}
     *
     * @since 6.3.0
     */
    @Override
    CsvSpec quoteChar(char quoteChar);

    /**
     * {@inheritDoc}
     *
     * @since 6.3.0
     */
    @Override
    CsvSpec quoteAll();

    /**
     * {@inheritDoc}
     *
     * @since 6.3.0
     */
    @Override
    CsvSpec quoteIf(Predicate<Object> condition);

    /**
     * {@inheritDoc}
     *
     * @since 5.0.0
     */
    @Override
    CsvSpec delimiter(String delimiter);

    /**
     * {@inheritDoc}
     */
    @Override
    CsvSpec lineSeparator(String lineSeparator);

}
