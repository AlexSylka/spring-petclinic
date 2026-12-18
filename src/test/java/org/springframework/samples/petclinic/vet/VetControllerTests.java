/*
 * Copyright 2012-2025 the original author or authors.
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

package org.springframework.samples.petclinic.vet;

import org.assertj.core.util.Lists;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for the {@link VetController}
 */

@WebMvcTest(VetController.class)
@DisabledInNativeImage
@DisabledInAotMode
class VetControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private VetRepository vets;

	private Vet james() {
		Vet james = new Vet();
		james.setFirstName("James");
		james.setLastName("Carter");
		james.setId(1);
		return james;
	}

	private Vet helen() {
		Vet helen = new Vet();
		helen.setFirstName("Helen");
		helen.setLastName("Leary");
		helen.setId(2);
		Specialty radiology = new Specialty();
		radiology.setId(1);
		radiology.setName("radiology");
		helen.addSpecialty(radiology);
		return helen;
	}

	@BeforeEach
	void setup() {
		given(this.vets.findAll()).willReturn(Lists.newArrayList(james(), helen()));
		given(this.vets.findAll(any(Pageable.class)))
			.willReturn(new PageImpl<Vet>(Lists.newArrayList(james(), helen())));

	}

	@Test
	void showVetListHtml() throws Exception {

		mockMvc.perform(MockMvcRequestBuilders.get("/vets.html?page=1"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("listVets"))
			.andExpect(view().name("vets/vetList"));

	}

	@Test
	void showVetListRedirectsOutOfBoundsPageToFirstPage() throws Exception {
		for (int page : List.of(0, 2)) {
			mockMvc.perform(get("/vets.html").param("page", Integer.toString(page)))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/vets.html?page=1"));
		}
	}

	@Test
	void showVetListHtmlRendersPaginationOnFirstPage() throws Exception {
		given(this.vets.findAll(any(Pageable.class)))
			.willReturn(new PageImpl<>(Lists.newArrayList(james(), helen()), PageRequest.of(0, 5), 12));

		mockMvc.perform(get("/vets.html?page=1"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("<ul class=\"pagination justify-content-center\">")))
			.andExpect(content().string(containsTags("<li class=\"page-item active\" aria-current=\"page\">",
					"<span class=\"page-link\">1</span>")))
			.andExpect(content().string(containsString("href=\"/vets.html?page=2\"")))
			.andExpect(content().string(containsString("href=\"/vets.html?page=3\"")))
			.andExpect(content().string(containsTags("<li class=\"page-item disabled\">",
					"<span class=\"page-link\" title=\"First\" aria-label=\"First\">")))
			.andExpect(content().string(containsTags("<li class=\"page-item disabled\">",
					"<span class=\"page-link\" title=\"Previous\" aria-label=\"Previous\">")))
			.andExpect(content().string(not(containsString("href=\"/vets.html?page=1\""))));
	}

	@Test
	void showVetListHtmlRendersPaginationOnLastPage() throws Exception {
		given(this.vets.findAll(any(Pageable.class)))
			.willReturn(new PageImpl<>(Lists.newArrayList(james(), helen()), PageRequest.of(2, 5), 12));

		mockMvc.perform(get("/vets.html?page=3"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsTags("<li class=\"page-item active\" aria-current=\"page\">",
					"<span class=\"page-link\">3</span>")))
			.andExpect(content().string(containsString("href=\"/vets.html?page=2\"")))
			.andExpect(content().string(containsTags("<li class=\"page-item disabled\">",
					"<span class=\"page-link\" title=\"Next\" aria-label=\"Next\">")))
			.andExpect(content().string(containsTags("<li class=\"page-item disabled\">",
					"<span class=\"page-link\" title=\"Last\" aria-label=\"Last\">")))
			.andExpect(content().string(not(containsString("href=\"/vets.html?page=3\""))));
	}

	@Test
	void showVetListHtmlRendersNoPaginationForSinglePage() throws Exception {
		mockMvc.perform(get("/vets.html?page=1"))
			.andExpect(status().isOk())
			.andExpect(content().string(not(containsString("class=\"pagination"))));
	}

	@Test
	void showResourcesVetList() throws Exception {
		ResultActions actions = mockMvc.perform(get("/vets").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk());
		actions.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.vetList[0].id").value(1));
	}

	private static Matcher<String> containsTags(String... tags) {
		String regex = Arrays.stream(tags)
			.map(tag -> Arrays.stream(tag.split(" ")).map(Pattern::quote).collect(Collectors.joining("\\s+")))
			.collect(Collectors.joining("\\s*"));
		return matchesPattern(Pattern.compile("(?s).*" + regex + ".*"));
	}

}
