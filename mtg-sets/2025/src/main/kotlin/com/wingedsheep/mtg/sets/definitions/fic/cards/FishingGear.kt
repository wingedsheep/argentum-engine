package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val FishingGear = card("Fishing Gear") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature deals combat damage to a player, exile the top card of that player's " +
        "library. If it's a permanent card, you may put it onto the battlefield under your control. If you " +
        "don't, create a 1/1 blue Fish creature token.\n" +
        "Equip {2}"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attachedToBySource()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.TriggeringPlayer))
            exile(top)
            val chosen = chooseUpTo(1, top, filter = GameObjectFilter.Permanent, prompt = "Put a permanent onto the battlefield")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.If(Conditions.Not(Conditions.CollectionContainsMatch(chosen)),
                Effects.CreateToken(power = 1, toughness = 1, colors = setOf(Color.BLUE), creatureTypes = setOf("Fish"), imageUri = "https://cards.scryfall.io/normal/front/c/5/c5a8b2c9-c933-4b91-afc0-b211145a348e.jpg?1783903469")
            ))
        }
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "461"
        artist = "Winona Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2a1b5b3-8d7a-4614-b7f9-d13db5654d03.jpg?1783904650"
        ruling("2025-10-02", "If you put an Aura onto the battlefield this way, you choose what it enchants as it enters the battlefield. This doesn't target any permanent or player, but it must be able to enchant that permanent or player. For example, you could put a green Aura onto the battlefield enchanting a creature with hexproof controlled by an opponent, but not one with protection from green.")
        ruling("2025-10-02", "You don't have to put the card on the battlefield even if it's a permanent card. You may choose to leave it in exile and create a 1/1 blue Fish token.")
    }
}
