package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Sigil of the Nayan Gods — Alara Reborn #78 (canonical printing)
 * {1}{G}{W} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +1/+1 for each creature you control.
 * Cycling {G/W}
 *
 * Hope Against Hope's bonus (a dynamic count of creatures the Aura's controller controls, which
 * includes the enchanted creature when you control it) plus Glassdust Hulk's hybrid cycling.
 */
val SigilOfTheNayanGods = card("Sigil of the Nayan Gods") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+1 for each creature you control.\n" +
        "Cycling {G/W} ({G/W}, Discard this card: Draw a card.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(),
            toughnessBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count()
        )
    }

    keywordAbility(KeywordAbility.cycling("{G/W}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Warren Mahy"
        flavorText = "As the elves learned the hymns of angels, the knights learned the roars of titans."
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a856dec4-fe4f-477c-9300-e9de86d3cc95.jpg?1783942424"
        ruling(
            "2009-05-01",
            "Sigil of the Nayan Gods's ability counts the number of creatures you control, regardless of " +
                "who controls the creature the Aura is enchanting. If you control the creature it's " +
                "enchanting, the bonus will include that creature too."
        )
    }
}
