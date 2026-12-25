package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KlawMasterOfSound = card("Klaw, Master of Sound") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Elemental Rogue Villain"
    power = 3
    toughness = 3
    oracleText = "Deathtouch\n" +
        "Whenever you play a card from exile, Klaw gains indestructible until end of turn.\n" +
        "Whenever Klaw deals combat damage to a player, look at the top card of that player's library, " +
        "then exile it face down. You may play it for as long as it remains exiled. Mana of any type can " +
        "be spent to cast a spell this way."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.or(Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZone(Zone.EXILE))), Triggers.you.playsLandFrom(Zone.EXILE))
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val card = gather(CardSource.TopOfLibrary(1, Player.TriggeringPlayer))
            exile(card, Player.TriggeringPlayer, faceDown = FaceDownMode.HIDDEN)
            run(Effects.GrantMayPlayFromExile(card, MayPlayExpiry.Permanent, withAnyManaType = true))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Ioannis Fiore"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c589d94-7cea-4d4c-91a8-4d939634a5e5.jpg?1783903287"
    }
}
