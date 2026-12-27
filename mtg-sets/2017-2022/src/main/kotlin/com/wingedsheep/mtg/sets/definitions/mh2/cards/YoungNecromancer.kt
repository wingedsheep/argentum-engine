package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val YoungNecromancer = card("Young Necromancer") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Warlock"
    power = 2
    toughness = 3
    oracleText = "When this creature enters, you may exile two cards from your graveyard. When you do, return target creature card from your graveyard to the battlefield."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.If(
            Conditions.CardsInGraveyardAtLeast(2),
            Effects.ReflexiveTrigger(action = Effects.Pipeline {
                val cards = gather(Zone.GRAVEYARD)
                exile(chooseExactly(2, cards, prompt = "Exile two cards from your graveyard"))
            }) {
                val creature = target(TargetFilter.CreatureInYourGraveyard)
                effect = Effects.Move(creature, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "Paul Scott Canavan"
        flavorText = "\"Who needs imaginary friends when you've got dead ones?\""
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84b5f6da-5e0f-4cce-92fe-7aa69124e265.jpg?1783926852"
        ruling("2021-06-18", "Young Necromancer's reflexive triggered ability (the one that returns a card to the battlefield) triggers when you exile two cards from your graveyard. Players may respond to that ability before the card is returned.")
    }
}
