package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter

val OpalGargoyle = card("Opal Gargoyle") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When an opponent casts a creature spell, if this permanent is an enchantment, it becomes a 2/2 " +
        "Gargoyle creature with flying."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature)
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            power = 2, toughness = 2,
            creatureTypes = setOf("Gargoyle"),
            removeTypes = setOf("ENCHANTMENT"),
            keywords = setOf(Keyword.FLYING),
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "25"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8a67943-8f07-445b-a84c-893879dae7ca.jpg?1783946373"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2008-04-01", "A \"creature spell\" is any spell with the type Creature, even if it has other types such as Artifact or Enchantment. Older cards of type Summon are also Creature spells.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
        ruling("2004-10-04", "It changes into a creature even if the spell is countered.")
        ruling("2004-10-04", "It triggers when the spell is cast, which means it becomes a creature before that spell resolves.")
    }
}
