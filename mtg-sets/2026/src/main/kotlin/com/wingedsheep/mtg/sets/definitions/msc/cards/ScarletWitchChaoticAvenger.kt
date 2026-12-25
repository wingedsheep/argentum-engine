package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.events.Recipient

val ScarletWitchChaoticAvenger = card("Scarlet Witch, Chaotic Avenger") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Mutant Warlock Hero"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever Scarlet Witch deals combat damage to a player, look at the top two cards of your " +
        "library, then exile them face down. Then you may cast a Hero or noncreature spell from among " +
        "cards exiled with Scarlet Witch without paying its mana cost."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(2))
            exile(top, faceDown = FaceDownMode.HIDDEN, linkToSource = true)
            val linked = gather(CardSource.FromLinkedExile())
            castOneForFree(linked, filter = GameObjectFilter.Any.withSubtype("Hero") or GameObjectFilter.Noncreature)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Solan"
        flavorText = "\"Reality is what I make of it.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/3/2308c274-40d8-490f-955e-67a57b89525a.jpg?1783903265"
    }
}
