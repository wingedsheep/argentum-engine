package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Gigantiform — Zendikar #162
 * {3}{G}{G} · Enchantment — Aura
 *
 * Kicker {4}
 * Enchant creature
 * Enchanted creature has base power and toughness 8/8 and has trample.
 * When this Aura enters, if it was kicked, you may search your library for a card named
 * Gigantiform, put it onto the battlefield, then shuffle.
 *
 * - Base 8/8 is [SetBasePowerToughnessStatic] (layer 7b), so pumps and counters still apply on
 *   top, per the 2009-10-01 rulings (Lignify's shape).
 * - The kicked trigger is an intervening "if" ([WasKicked]) and optional ("you may search"):
 *   declining skips the search and the shuffle.
 * - The fetched Gigantiform isn't cast, so it doesn't target: the library-search move puts an
 *   Aura onto the battlefield through the CR 303.4f host choice, which ignores shroud/hexproof
 *   but still honors "Enchant creature" and protection; with no legal host it stays in the
 *   library (CR 303.4g). It isn't kicked, so it doesn't fetch a third copy.
 */
val Gigantiform = card("Gigantiform") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Kicker {4}\n" +
        "Enchant creature\n" +
        "Enchanted creature has base power and toughness 8/8 and has trample.\n" +
        "When this Aura enters, if it was kicked, you may search your library for a card named " +
        "Gigantiform, put it onto the battlefield, then shuffle."

    keywordAbility(KeywordAbility.kicker("{4}"))

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = SetBasePowerToughnessStatic(8, 8)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = WasKicked
        optional = true
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Gigantiform"),
            destination = SearchDestination.BATTLEFIELD
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "162"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa476306-9d6b-45ed-9e6c-fd4aee6592e7.jpg?1783942136"
        ruling(
            "2009-10-01",
            "Gigantiform overwrites all previous effects that set the enchanted creature's power and toughness " +
                "to specific values. Other effects that set its power or toughness to specific values that start " +
                "to apply after Gigantiform becomes attached to it will overwrite Gigantiform."
        )
        ruling(
            "2009-10-01",
            "Effects that modify the enchanted creature's power or toughness, such as the effects of Giant " +
                "Growth or Glorious Anthem, will apply to it no matter when they started to take effect. The same " +
                "is true for counters that change the creature's power or toughness (such as +1/+1 counters) and " +
                "effects that switch its power and toughness."
        )
        ruling(
            "2009-10-01",
            "Although the Gigantiform cast as a spell targets a creature, the Gigantiform put onto the " +
                "battlefield as a result of the first one's triggered ability does not. It may be attached to a " +
                "creature with shroud, for example. However, it may not be attached to a creature that couldn't " +
                "be enchanted by it, such as a creature with protection from green. You don't choose which " +
                "creature it will be attached to until it enters. Once you choose which creature to attach it " +
                "to, it's too late for players to respond."
        )
        ruling(
            "2009-10-01",
            "If the creature targeted by the Gigantiform spell is an illegal target by the time Gigantiform " +
                "resolves, the spell doesn't resolve. It won't enter, so you won't get to search your library " +
                "for another Gigantiform."
        )
    }
}
