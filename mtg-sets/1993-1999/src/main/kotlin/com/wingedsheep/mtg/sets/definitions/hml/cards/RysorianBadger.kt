package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RysorianBadger = card("Rysorian Badger") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Badger"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks and isn't blocked, you may exile up to two target creature cards " +
        "from defending player's graveyard. If you do, you gain 1 life for each card exiled this way and " +
        "this creature assigns no combat damage this turn."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        targets(
            TargetFilter.CreatureInGraveyard.ownedBy(EffectTarget.PlayerRef(Player.DefendingPlayer)),
            count = 2, minCount = 0
        )
        effect = Effects.May(
            Effects.Pipeline {
                val cards = gather(CardSource.ChosenTargets)
                val exiled = moveTracked(cards, CardDestination.ToZone(Zone.EXILE))
                run(Effects.GainLife(exiled.count))
                run(Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self))
            },
            prompt = "Exile the chosen cards and gain life instead of assigning combat damage this turn?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab87a387-678b-4913-a0c7-85f0238cee26.jpg?1783947277"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
