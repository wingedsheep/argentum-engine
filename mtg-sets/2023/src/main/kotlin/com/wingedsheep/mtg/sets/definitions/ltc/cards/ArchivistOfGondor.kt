package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.PlayerHasDesignation
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArchivistOfGondor = card("Archivist of Gondor") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Advisor"
    power = 2
    toughness = 3
    oracleText = "When your commander deals combat damage to a player, if there is no monarch, you become the " +
        "monarch.\n" +
        "At the beginning of the monarch's end step, that player draws a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.commander().ownedByYou()).dealsCombatDamage(Recipient.AnyPlayer)
        interveningIf = Conditions.Not(Conditions.Any(Conditions.YouAreTheMonarch, Conditions.AnOpponentIsTheMonarch))
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        triggerRestriction = PlayerHasDesignation(Player.ActivePlayer, PlayerDesignation.MONARCH)
        effect = Effects.DrawCards(1, EffectTarget.PlayerRef(Player.ActivePlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Wisnu Tan"
        flavorText = "\"If indeed you look only, as you say, for records of ancient days and the beginnings of the City, read on!\""
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec691418-1075-477f-b0df-f0d064588baf.jpg?1783916032"
        ruling("2023-06-16", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2023-06-16", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
        ruling("2023-06-16", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2023-06-16", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2023-06-16", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
    }
}
