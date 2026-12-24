package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RamirezDepietroPillager = card("Ramirez DePietro, Pillager") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Pirate"
    power = 4
    toughness = 3
    oracleText = "When Ramirez DePietro enters, you lose 2 life and create two Treasure tokens.\n" +
        "Whenever one or more Pirates you control deal combat damage to a player, exile the top card of " +
        "that player's library. You may cast that card for as long as it remains exiled."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.LoseLife(2, EffectTarget.Controller) then Effects.CreateTreasure(2)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Permanent.withSubtype("Pirate")).dealCombatDamageToAPlayer()
        effect = Effects.Pipeline {
            val card = gather(CardSource.TopOfLibrary(1, Player.TriggeringPlayer))
            exile(card, Player.TriggeringPlayer)
            run(Effects.GrantMayPlayFromExile(card, expiry = MayPlayExpiry.Permanent, nonLandOnly = true))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "38"
        artist = "Anna Steinbauer"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91f65272-fee1-4076-b5b2-2e04001cf1ea.jpg?1783921463"
        ruling("2022-09-09", "You may not play lands exiled with the last ability.")
        ruling("2022-09-09", "You must pay all costs and follow all normal timing rules for spells cast with Ramirez DePietro, Pillager's last ability.")
    }
}
