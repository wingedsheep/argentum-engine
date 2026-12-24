package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient

val SanwellAvengerAce = card("Sanwell, Avenger Ace") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Pilot"
    power = 3
    toughness = 1
    oracleText = "As long as an artifact creature you control is attacking, prevent all damage that would be dealt " +
        "to Sanwell.\n" +
        "Whenever Sanwell becomes tapped, exile the top six cards of your library. You may cast a Vehicle " +
        "or artifact creature spell from among them. Then put the rest on the bottom of your library in a " +
        "random order."

    replacementEffect(
        PreventDamage(
            amount = null,
            restrictions = listOf(Conditions.YouControl(GameObjectFilter.ArtifactCreature.attacking())),
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self, damageType = DamageType.Any)
        )
    )

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(6))
            val exiled = moveTracked(cards, CardDestination.ToZone(Zone.EXILE))
            val chosen = chooseSpell(
                exiled,
                filter = GameObjectFilter.ArtifactCreature or GameObjectFilter.Any.withSubtype("Vehicle"),
                prompt = "You may cast a Vehicle or artifact creature spell"
            )
            run(Effects.CastFromCollection(chosen))
            val rest = filter(exiled, GameObjectFilter.Any.currentlyIn(Zone.EXILE))
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Josu Hernaiz"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70cb4359-8e57-4d1a-bf1f-c188555376ce.jpg?1783919724"
        ruling("2022-10-14", "If Sanwell, Avenger Ace is somehow an artifact creature, its first ability will see itself while it is attacking.")
        ruling("2022-10-14", "You must pay all costs for a spell cast using Sanwell's last ability.")
        ruling("2022-10-14", "If you choose not to cast a spell this way, it goes to the bottom of the library with the other exiled cards. You can't wait and cast it later.")
    }
}
