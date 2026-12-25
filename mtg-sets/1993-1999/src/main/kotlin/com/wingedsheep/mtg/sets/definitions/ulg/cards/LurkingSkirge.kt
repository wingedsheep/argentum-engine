package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LurkingSkirge = card("Lurking Skirge") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When a creature is put into an opponent's graveyard from the battlefield, if this permanent is an " +
        "enchantment, it becomes a 3/2 Phyrexian Imp creature with flying."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.ownedByOpponent()).dies()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            power = 3, toughness = 2,
            creatureTypes = setOf("Phyrexian", "Imp"),
            keywords = setOf(Keyword.FLYING),
            removeTypes = setOf("ENCHANTMENT"),
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Daren Bader"
        flavorText = "They never miss a funeral."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/9063cc12-a822-4488-856e-93d70ecfe37f.jpg?1783946241"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
    }
}
