package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Scalpelexis — Judgment #50 (canonical printing)
 * {4}{U} · Creature — Beast · 1/5
 *
 * Flying
 * Whenever this creature deals combat damage to a player, that player exiles the top four cards
 * of their library. If two or more of those cards have the same name, repeat this process.
 *
 * A do-while loop ([Effects.RepeatWhile]), the same shape as The Tale of Tamiyo: each pass exiles
 * the damaged player's top four ([Patterns.Library.exileTop], stored under `Patterns.Library.exiledTop`), and the
 * repeat condition reads that pass's collection. "Two or more of those cards have the same name"
 * is "fewer distinct names than cards": `distinctNamesIn(exiledTop) < distinctEntitiesIn(exiledTop)`.
 * An empty library exiles nothing, so the loop ends (0 < 0 is false).
 */
val Scalpelexis = card("Scalpelexis") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beast"
    power = 1
    toughness = 5
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Whenever this creature deals combat damage to a player, that player exiles the top four " +
        "cards of their library. If two or more of those cards have the same name, repeat this process."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.RepeatWhile(
            body = Patterns.Library.exileTop(4, EffectTarget.PlayerRef(Player.TriggeringPlayer)),
            repeatCondition = RepeatCondition.WhileCondition(
                Conditions.CompareAmounts(
                    DynamicAmounts.distinctNamesIn(Patterns.Library.exiledTop),
                    ComparisonOperator.LT,
                    DynamicAmounts.distinctEntitiesIn(Patterns.Library.exiledTop),
                )
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29c3b7fa-78e7-4a0c-bcdc-4b829638e3f6.jpg?1783945127"
        ruling(
            "2004-10-04",
            "The “repeat this process” means to repeat as often as it takes to not get a matching pair."
        )
    }
}
