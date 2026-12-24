package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HansEriksson = card("Hans Eriksson") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Scout"
    power = 1
    toughness = 4
    oracleText = "Whenever Hans Eriksson attacks, reveal the top card of your library. If it's a creature card, put " +
        "it onto the battlefield tapped and attacking defending player or a planeswalker they control. " +
        "Otherwise, put that card into your hand. When you put a creature card onto the battlefield this " +
        "way, it fights Hans Eriksson."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1), revealed = true)
            val (creature, other) = filterSplit(top, GameObjectFilter.Creature)
            toHand(other)
            val entered = moveTracked(
                creature,
                CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.TappedAndAttacking),
                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
                attackedPlayer = EffectTarget.PlayerRef(Player.DefendingPlayer),
            )
            ifNotEmpty(entered) {
                run(Effects.ReflexiveTrigger(
                    action = Effects.Nothing,
                    optional = false,
                    reflexiveEffect = Effects.Fight(entered.asTarget(0), EffectTarget.Self),
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "279"
        artist = "Ryan Pancoast"
        flavorText = "\"Nothing could ruin such a fine day, Saffi.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24a0babe-8da4-4c95-9cdf-626a5c5e2e5c.jpg?1783928773"
        ruling("2020-11-10", "The defending player is the player Hans Eriksson is attacking or the controller of the planeswalker Hans Eriksson is attacking.")
        ruling("2020-11-10", "Putting a creature card onto the battlefield this way causes a second reflexive triggered ability to trigger. Players may respond to this ability before it resolves.")
        ruling("2020-11-10", "If the creature card you put onto the battlefield isn't on the battlefield or isn't a creature as the reflexive triggered ability resolves, neither that creature nor Hans will deal or be dealt damage. The same is true if Hans isn't on the battlefield or isn't a creature at that time.")
    }
}
