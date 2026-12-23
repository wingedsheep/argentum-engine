package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.FeasibilityCheck
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LimDulsPaladin = card("Lim-Dûl's Paladin") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Human Knight"
    power = 0
    toughness = 3
    oracleText = "Trample\n" +
        "At the beginning of your upkeep, you may discard a card. If you don't, sacrifice this creature " +
        "and draw a card.\n" +
        "Whenever this creature becomes blocked, it gets +6/+3 until end of turn.\n" +
        "Whenever this creature attacks and isn't blocked, it assigns no combat damage this turn and " +
        "defending player loses 4 life."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            effect = Effects.Discard(1),
            otherwise = Effects.SacrificeTarget(EffectTarget.Self) then Effects.DrawCards(1),
            prompt = "Discard a card? If you don't, sacrifice Lim-Dûl's Paladin and draw a card.",
            feasibility = FeasibilityCheck.HasCardsInZone(Zone.HAND),
        )
    }

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.ModifyStats(6, 3, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        effect = Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self, Duration.EndOfTurn) then
            Effects.LoseLife(4, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Christopher Rush"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44be2d66-359e-4cc1-9670-119cb9c7d5f5.jpg?1783947165"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
