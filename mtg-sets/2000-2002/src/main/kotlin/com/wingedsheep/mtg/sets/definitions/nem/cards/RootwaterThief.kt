package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RootwaterThief = card("Rootwater Thief") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Rogue"
    power = 1
    toughness = 2
    oracleText = "{U}: This creature gains flying until end of turn.\n" +
        "Whenever this creature deals combat damage to a player, you may pay {2}. If you do, search that " +
        "player's library for a card and exile it, then the player shuffles."

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{2}"),
            then = Effects.Pipeline {
                val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.TriggeringPlayer), search = true)
                val card = chooseExactly(1, library, prompt = "Search that player's library for a card to exile")
                exile(card, Player.TriggeringPlayer)
                run(Effects.ShuffleLibrary(EffectTarget.PlayerRef(Player.TriggeringPlayer)))
                run(EmitLibrarySearchedEventEffect)
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38addef3-1dd7-41a1-9706-3be5c86a58c9.jpg?1783945833"
    }
}
