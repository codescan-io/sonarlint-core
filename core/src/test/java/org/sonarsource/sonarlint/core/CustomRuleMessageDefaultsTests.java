/*
 * SonarLint Core - Implementation
 * Copyright (C) 2016-2023 SonarSource SA
 * mailto:info AT sonarsource DOT com
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */
package org.sonarsource.sonarlint.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CustomRuleMessageDefaultsTests {

  private static final Set<String> XPATH_TEMPLATE_PARAMS = Set.of("xpath", "message");

  @Test
  void fills_message_from_rule_key_when_custom_rule_has_none() {
    Map<String, String> params = new HashMap<>(Map.of("xpath", "//CatchStatement"));

    CustomRuleMessageDefaults.fillMissingMessage(params, XPATH_TEMPLATE_PARAMS, "sf:Detect_Empty_Catch_Block", "sf:XPathRule");

    assertThat(params).containsEntry("message", "Detect Empty Catch Block").containsEntry("xpath", "//CatchStatement");
  }

  @Test
  void replaces_blank_message() {
    Map<String, String> params = new HashMap<>(Map.of("xpath", "//CatchStatement", "message", "  "));

    CustomRuleMessageDefaults.fillMissingMessage(params, XPATH_TEMPLATE_PARAMS, "sf:Detect_System_debug", "sf:XPathRule");

    assertThat(params).containsEntry("message", "Detect System debug");
  }

  @Test
  void keeps_message_set_on_server() {
    Map<String, String> params = new HashMap<>(Map.of("xpath", "//CatchStatement", "message", "Empty catch found"));

    CustomRuleMessageDefaults.fillMissingMessage(params, XPATH_TEMPLATE_PARAMS, "sf:Detect_Empty_Catch_Block", "sf:XPathRule");

    assertThat(params).containsEntry("message", "Empty catch found");
  }

  @Test
  void leaves_rules_without_template_unchanged() {
    Map<String, String> params = new HashMap<>();

    CustomRuleMessageDefaults.fillMissingMessage(params, Set.of("message"), "sf:SystemDebug", null);

    assertThat(params).isEmpty();
  }

  @Test
  void leaves_templates_without_message_setting_unchanged() {
    Map<String, String> params = new HashMap<>(Map.of("regex", ".*"));

    CustomRuleMessageDefaults.fillMissingMessage(params, Set.of("regex"), "java:MyCustomRule", "java:S124");

    assertThat(params).doesNotContainKey("message");
  }

  @Test
  void uses_whole_key_when_name_part_is_empty() {
    assertThat(CustomRuleMessageDefaults.messageFromRuleKey("sf:___")).isEqualTo("sf:___");
    assertThat(CustomRuleMessageDefaults.messageFromRuleKey("NoRepo_Rule")).isEqualTo("NoRepo Rule");
  }
}
