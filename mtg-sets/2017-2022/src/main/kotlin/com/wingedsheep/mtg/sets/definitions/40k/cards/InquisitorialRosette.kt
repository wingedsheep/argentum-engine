package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val InquisitorialRosette = card("Inquisitorial Rosette") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Inquisition Agents — Whenever equipped creature attacks, create a 2/2 white Astartes Warrior " +
        "creature token with vigilance that's attacking. Then attacking creatures gain menace until end of " +
        "turn.\n" +
        "Equip {3} ({3}: Attach to target creature you control. Equip only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Astartes", "Warrior"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.VIGILANCE),
            attacking = true, attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
            imageUri = "https://cards.scryfall.io/normal/front/2/0/2077e1c1-744b-4379-b4ab-220642873c2d.jpg?1783920668"
        ) then Patterns.Group.grantKeywordToAll(Keyword.MENACE, GroupFilter(GameObjectFilter.Creature.attacking()))
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "159"
        artist = "Álvaro Calvo Escudero"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d44935ea-e8f4-45b1-8bce-e8665317d801.jpg?1783920818"
        ruling("2022-10-07", "Although the tokens enter the battlefield attacking, they were never declared as attacking creatures. Abilities that trigger whenever a creature attacks won't trigger.")
        ruling("2022-10-07", "For the triggered ability, you declare which player or planeswalker the token is attacking as you put it onto the battlefield. It doesn't have to be the same player or planeswalker the equipped creature is attacking.")
    }
}
