package com.wingedsheep.mtg.sets.definitions.rex.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RavenousTyrannosaurus = card("Ravenous Tyrannosaurus") {
    manaCost = "{4}{R}{G}"
    colorIdentity = "GR"
    typeLine = "Creature — Dinosaur"
    power = 6
    toughness = 6
    oracleText = "Devour 3 (As this creature enters, you may sacrifice any number of creatures. It enters with three times that many +1/+1 counters on it.)\n" +
        "Whenever this creature attacks, it deals damage equal to its power to up to one other target creature. Excess damage is dealt to that creature's controller instead."

    keywords(Keyword.DEVOUR)
    keywordAbility(KeywordAbility.devour(3))
    replacementEffect(EntersWithDevour(multiplier = 3))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.OtherCreature, optional = true)
        effect = Effects.DealDamageExcessToController(DynamicAmounts.sourcePower(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Raymond Swanland"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2be38927-637b-4dce-b228-83ce4f50c4a4.jpg?1783913633"
        ruling("2023-11-10", "Ravenous Tyrannosaurus can't devour creatures entering the battlefield at the same time as it.")
        ruling("2023-11-10", "Once you've determined how much damage is excess, Ravenous Tyrannosaurus simultaneously deals damage to the target creature and its controller. This damage may be modified by replacement or prevention effects.")
        ruling("2023-11-10", "Excess damage is calculated in a way similar to the way trample is handled. Start with the amount of damage being dealt to the creature and determine what is lethal. Usually, this is the creature's toughness minus the damage already marked on it, ignoring any replacement or prevention effects that will modify this damage. Also ignore whether the creature won't actually be destroyed by this damage, perhaps because it has indestructible.")
    }
}
