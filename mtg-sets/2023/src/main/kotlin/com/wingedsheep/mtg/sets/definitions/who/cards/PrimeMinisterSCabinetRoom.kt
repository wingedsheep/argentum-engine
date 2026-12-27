package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PrimeMinisterSCabinetRoom = card("Prime Minister's Cabinet Room") {
    colorIdentity = ""
    typeLine = "Plane — Earth"
    oracleText = "At the beginning of combat on your turn, up to one target creature you control becomes a copy of target creature an opponent controls.\nWill of the council — Whenever chaos ensues, starting with you, each player votes for a creature you don't control. Exile each creature with the most votes or tied for most votes."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val recipient = target(TargetFilter.CreatureYouControl, optional = true)
        val original = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.EachPermanentBecomesCopyOfTarget(original, affected = recipient)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature.youDontControl())
            exile(vote(creatures))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "596"
        artist = "Anthony Devine"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/291478b8-a8f6-4449-8cd8-9d70484d3398.jpg?1783914452"
        ruling("2023-10-13", "If it becomes a copy of a token creature, it copies the original characteristics of that token as defined by the effect that created the token. It won't become a token creature.")
        ruling("2023-10-13", "If the creature an opponent controls is an illegal target as the ability resolves, nothing happens and the creature you control remains as it was.")
        ruling("2023-10-13", "The target creature you control copies the printed values of the other creature plus any copy effects that have been applied to it. It won't copy any other effects that have changed that creature's power, toughness, color, and so on. It also won't copy any counters on the creature, but it will retain any counters it already had on it.")
        ruling("2023-10-13", "When a creature becomes a copy of another creature, it's neither entering nor leaving the battlefield. Any enters-the-battlefield or leaves-the-battlefield abilities won't trigger.")
    }
}
