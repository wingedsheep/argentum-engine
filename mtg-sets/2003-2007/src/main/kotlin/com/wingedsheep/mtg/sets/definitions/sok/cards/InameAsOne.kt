package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val InameAsOne = card("Iname as One") {
    manaCost = "{8}{B}{B}{G}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Spirit"
    power = 8
    toughness = 8
    oracleText = "When Iname as One enters, if you cast it from your hand, you may search your library for a Spirit permanent card, put it onto the battlefield, then shuffle.\n" +
        "When Iname as One dies, you may exile it. If you do, return target Spirit permanent card from your graveyard to the battlefield."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasCastFromHand
        optional = true
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Permanent.withSubtype("Spirit"),
            destination = SearchDestination.BATTLEFIELD
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        optional = true
        val t = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Spirit").ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.IfYouDo(
            action = Effects.Move(EffectTarget.Self, Zone.EXILE, fromZone = Zone.GRAVEYARD),
            then = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD),
            successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.EXILED)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "151"
        artist = "Stephen Tappin"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e13f122-0dfe-42f3-9815-9ae1a29fca99.jpg?1783944133"
        ruling("2005-06-01", "Iname can target itself with the graveyard-triggered ability, but it will be exiled and the ability won't be able to return Iname.")
        ruling("2005-06-01", "Effects that put Iname onto the battlefield don't cause its \"enters\" ability to trigger.")
        ruling("2005-06-01", "You aren't required to exile Iname. If you don't, the target Spirit card isn't returned to the battlefield.")
        ruling("2013-07-01", "In a Commander game where this card is your commander, casting it from the Command zone does not count as casting it from your hand.")
        ruling("2013-09-20", "If a creature (such as Clone) enters the battlefield as a copy of this creature, the copy's \"enters-the-battlefield\" ability will still trigger as long as you cast that creature spell from your hand.")
        ruling("2021-06-18", "If Iname is your commander in a game of Commander, you may choose to put it in the command zone after it dies, but if you do, you won't be able to exile it. If you do exile it, you may put it into the command zone from exile after resolving its ability.")
    }
}
