package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GougedZealot = card("Gouged Zealot") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Cyclops Berserker"
    power = 4
    toughness = 3
    oracleText = "Reach\n" +
        "Delirium — Whenever this creature attacks, if there are four or more card types among cards in your graveyard, this creature deals 1 damage to each creature defending player controls."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.Delirium()
        effect = Patterns.Group.dealDamageToAll(
            1, GroupFilter(GameObjectFilter.Creature.targetPlayerControls(EffectTarget.PlayerRef(Player.DefendingPlayer)))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "131"
        artist = "Nicholas Gregory"
        flavorText = "He can't fear what he can't see."
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c0595a6-a9e5-4ea8-b733-382e6c365759.jpg?1783926843"
        ruling("2021-06-18", "The card types that can appear in a graveyard are artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Legendary, basic, and snow are supertypes, not card types; Cyclops and Berserker are subtypes, not card types.")
        ruling("2021-06-18", "Gouged Zealot's triggered ability checks whether there are four or more card types among cards in your graveyard to see if it triggers. If you don't, the ability won't trigger at all. The ability will check again as it tries to resolve. If you don't at that time, the ability won't do anything. The specific cards in your graveyard may change between the two checks.")
    }
}
