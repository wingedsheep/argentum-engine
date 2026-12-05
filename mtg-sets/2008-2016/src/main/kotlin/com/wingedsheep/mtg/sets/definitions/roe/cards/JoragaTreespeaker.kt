package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Joraga Treespeaker
 * {G}
 * Creature — Elf Druid
 * 1/1
 *
 * Level up {1}{G} ({1}{G}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-4 — 1/2, "{T}: Add {G}{G}."
 * LEVEL 5+ — 1/4, Elves you control have "{T}: Add {G}{G}."
 *
 * At level 5+ the Treespeaker is itself an Elf, so it keeps the mana ability through the group grant
 * (Scryfall ruling 2010-06-15).
 */
val JoragaTreespeaker = card("Joraga Treespeaker") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    oracleText = "Level up {1}{G} ({1}{G}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-4\n1/2\n{T}: Add {G}{G}.\n" +
        "LEVEL 5+\n1/4\nElves you control have \"{T}: Add {G}{G}.\""
    power = 1
    toughness = 1

    levelUp("{1}{G}")
    levelStriation(1, 4, power = 1, toughness = 2) {
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddMana(Color.GREEN, 2)
            manaAbility = true
            timing = TimingRule.ManaAbility
        }
    }
    levelStriation(5, power = 1, toughness = 4) {
        staticAbility(
            GrantActivatedAbility(
                ability = grantedActivatedAbility {
                    cost = Costs.Tap
                    effect = Effects.AddMana(Color.GREEN, 2)
                    manaAbility = true
                    timing = TimingRule.ManaAbility
                },
                filter = GroupFilter(GameObjectFilter.Permanent.withSubtype("Elf").youControl())
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "190"
        artist = "Cyril Van Der Haegen"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/1132218d-56cd-441e-9006-df3c50344491.jpg?1783941963"
        ruling("2010-06-15", "If Joraga Treespeaker is level 5 or greater, it grants the mana ability to each Elf you control, including itself.")
        ruling("2010-06-15", "A creature's level is based on how many level counters it has on it, not how many times its level up ability has been activated or has resolved.")
    }
}
