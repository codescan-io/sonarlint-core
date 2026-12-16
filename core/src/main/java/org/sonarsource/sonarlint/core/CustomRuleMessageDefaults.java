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

import java.util.Map;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;

/**
 * Custom rules created on the server from a template (for example the Apex "XPath rule template") can be saved
 * without a "message". The server still reports them with the rule name as the message, but in the IDE the analyzer
 * receives no message at all. The Apex analyzer then fails with a NullPointerException as soon as such a rule reports
 * an issue on a line that already has another issue, and every issue not yet reported for that file is lost.
 * <p>
 * To avoid that, give such rules a readable message built from their rule key, which mirrors the server behaviour
 * (e.g. "sf:Detect_Empty_Catch_Block" becomes "Detect Empty Catch Block").
 */
final class CustomRuleMessageDefaults {

  static final String MESSAGE_PARAM = "message";

  private CustomRuleMessageDefaults() {
  }

  /**
   * Fills in the "message" setting when the rule is based on a template, the template declares a "message"
   * setting, and no non-blank message was provided. Changes {@code effectiveParams} in place.
   */
  static void fillMissingMessage(Map<String, String> effectiveParams, Set<String> templateParamKeys, String ruleKey, String templateKey) {
    if (StringUtils.isBlank(templateKey) || !templateParamKeys.contains(MESSAGE_PARAM)) {
      return;
    }
    if (StringUtils.isNotBlank(effectiveParams.get(MESSAGE_PARAM))) {
      return;
    }
    effectiveParams.put(MESSAGE_PARAM, messageFromRuleKey(ruleKey));
  }

  static String messageFromRuleKey(String ruleKey) {
    var colon = ruleKey.indexOf(':');
    var ruleName = colon >= 0 ? ruleKey.substring(colon + 1) : ruleKey;
    var readable = StringUtils.normalizeSpace(ruleName.replace('_', ' '));
    return readable.isEmpty() ? ruleKey : readable;
  }
}
