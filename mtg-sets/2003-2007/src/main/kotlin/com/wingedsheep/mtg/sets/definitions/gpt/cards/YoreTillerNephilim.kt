package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val YoreTillerNephilim = card("Yore-Tiller Nephilim") {
    manaCost = "{W}{U}{B}{R}"
    colorIdentity = "WUBR"
    typeLine = "Creature — Nephilim"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks, return target creature card from your graveyard to the battlefield tapped and attacking."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Pipeline {
            val creature = gather(CardSource.ChosenTargets)
            move(
                creature,
                CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.TappedAndAttacking),
                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Jeremy Jarvis"
        flavorText = "When it awoke, the worms of the earth hissed in a chorus of beckoning."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/0247d76c-dee4-4d1b-9c25-faa56171541e.jpg"
        ruling("2006-02-01", "The creature you put onto the battlefield from your graveyard is attacking, even if the attack couldn't legally be declared (for example, if that creature has defender or an effect says that no more than one creature can attack).")
        ruling("2006-02-01", "Putting an attacking creature onto the battlefield doesn't trigger \"When this creature attacks\" abilities. It also won't check attacking restrictions, costs, or requirements.")
        ruling("2006-02-01", "In a multiplayer game in which you're allowed to attack only one player each combat, the new creature will be attacking the same player as Yore-Tiller Nephilim. In a multiplayer game in which you may attack multiple players, you choose the player the new creature is attacking. It must be a player you're allowed to attack.")
    }
}
