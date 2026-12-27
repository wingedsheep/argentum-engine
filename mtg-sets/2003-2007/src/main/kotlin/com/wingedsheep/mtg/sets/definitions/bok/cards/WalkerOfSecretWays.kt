package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ninjutsu
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WalkerOfSecretWays = card("Walker of Secret Ways") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Ninja"
    power = 1
    toughness = 2
    oracleText = "Ninjutsu {1}{U} ({1}{U}, Return an unblocked attacker you control to hand: Put this card onto the battlefield from your hand tapped and attacking.)\n" +
        "Whenever this creature deals combat damage to a player, look at that player's hand.\n" +
        "{1}{U}: Return target Ninja you control to its owner's hand. Activate only during your turn."

    ninjutsu("{1}{U}")

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.LookAtHand(EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        val t = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Ninja").youControl()))
        effect = Effects.ReturnToHand(t)
        restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "60"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34469923-9a48-4fa5-aff8-4e09926f039f.jpg?1783944200"
    }
}
