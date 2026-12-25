package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KenkuArtificer = card("Kenku Artificer") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Artificer"
    power = 1
    toughness = 1
    oracleText = "Homunculus Servant — When this creature enters, put three +1/+1 counters on up to one target " +
        "noncreature artifact. That artifact becomes a 0/0 Homunculus artifact creature with flying."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Artifact.notCreature()), optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, t) then Effects.BecomeCreature(t, 0, 0, creatureTypes = setOf("Homunculus"), keywords = setOf(Keyword.FLYING), duration = Duration.Permanent)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Dave Greco"
        flavorText = "Though her words may be unoriginal, her creations are anything but."
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20f30aca-5055-45f1-9121-e7a5675f07e4.jpg?1783922786"
        ruling("2022-06-10", "If the target artifact is an attached Equipment, it becomes unattached. If an Equipment without reconfigure becomes an artifact creature, it can't be attached to another creature.")
        ruling("2022-06-10", "Kenku Artificer doesn't remove any abilities the target artifact has.")
        ruling("2022-06-10", "The resulting artifact creature will be able to attack on your turn if it's been under your control continuously since the turn began. That is, it doesn't matter how long it's been a creature, just how long it's been on the battlefield.")
        ruling("2022-06-10", "If the target noncreature artifact is a Vehicle, its power and toughness will be set to 0/0. Crewing that Vehicle will not restore its power and toughness.")
        ruling("2022-06-10", "The artifact retains any types, subtypes, or supertypes it has.")
    }
}
