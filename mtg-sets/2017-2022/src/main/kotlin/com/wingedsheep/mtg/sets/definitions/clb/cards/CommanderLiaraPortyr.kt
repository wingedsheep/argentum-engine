package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val CommanderLiaraPortyr = card("Commander Liara Portyr") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Soldier"
    power = 5
    toughness = 3
    oracleText = "Whenever you attack, spells you cast from exile this turn cost {X} less to cast, where X is the " +
        "number of players being attacked. Exile the top X cards of your library. Until end of turn, you " +
        "may cast spells from among those exiled cards."

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.Pipeline {
            val count = storeNumber(DynamicAmounts.playerCount(Player.EachAttackedPlayer))
            run(Effects.ReduceSpellCosts(GameObjectFilter.Any.cast(Zone.EXILE), count.amount))
            val exiled = moveTracked(gather(CardSource.TopOfLibrary(count.amount, Player.You)), CardDestination.ToZone(Zone.EXILE))
            run(Effects.GrantMayPlayFromExile(exiled, MayPlayExpiry.EndOfTurn, nonLandOnly = true))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "270"
        artist = "David Rapoza"
        flavorText = "\"It's a ghoul-eat-you world out there. Follow my orders if you want to survive.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9ac8b247-455e-4a3f-9f88-b20918c36cc3.jpg?1783922695"
        ruling("2022-06-10", "If you attack a planeswalker but don't also attack that planeswalker's controller, that player won't count toward the value of X.")
        ruling("2022-06-10", "Commander Liara Portyr's triggered ability reduces the cost of all spells you cast from exile, even if you are casting them with a different permission. For example, if you are casting an exiled permanent spell with an Adventure in the same turn that this triggered ability resolved, it would cost {X} less to cast.")
        ruling("2022-06-10", "Commander Liara Portyr doesn't have to be among the attacking creatures.")
    }
}
