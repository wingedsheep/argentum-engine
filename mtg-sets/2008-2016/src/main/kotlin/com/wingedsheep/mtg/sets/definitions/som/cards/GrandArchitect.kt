package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Grand Architect
 * {1}{U}{U}
 * Creature — Vedalken Artificer
 * Other blue creatures you control get +1/+1.
 * {U}: Target artifact creature becomes blue until end of turn.
 * Tap an untapped blue creature you control: Add {C}{C}. Spend this mana only to cast artifact
 * spells or activate abilities of artifacts.
 * 1/3
 */
val GrandArchitect = card("Grand Architect") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Artificer"
    power = 1
    toughness = 3
    oracleText = "Other blue creatures you control get +1/+1.\n" +
        "{U}: Target artifact creature becomes blue until end of turn.\n" +
        "Tap an untapped blue creature you control: Add {C}{C}. Spend this mana only to cast artifact spells or activate abilities of artifacts."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.BLUE).youControl(),
                excludeSelf = true
            )
        )
    }

    activatedAbility {
        cost = Costs.Mana("{U}")
        val creature = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        effect = Effects.ChangeColor(creature, colors = setOf(Color.BLUE))
        description = "{U}: Target artifact creature becomes blue until end of turn."
    }

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Creature.withColor(Color.BLUE))
        effect = Effects.AddColorlessMana(
            2,
            restriction = ManaRestriction.CardTypeSpellsOrAbilitiesOnly(
                cardType = CardType.ARTIFACT,
                allowSpells = true,
                allowAbilities = true,
            )
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
        description = "Tap an untapped blue creature you control: Add {C}{C}. Spend this mana only to cast " +
            "artifact spells or activate abilities of artifacts."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c59599de-c781-4c26-a159-cbf0cd72d361.jpg?1783941738"
        ruling(
            "2020-08-07",
            "Grand Architect's second ability causes the affected artifact creature to lose any other " +
                "colors it has, but it doesn't cause it to stop being an artifact."
        )
        ruling(
            "2020-08-07",
            "You can tap any untapped blue creature you control, including one you haven't controlled " +
                "continuously since the beginning of your most recent turn, to pay the cost of Grand " +
                "Architect's mana ability. This includes Grand Architect itself."
        )
    }
}
