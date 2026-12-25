package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MariTheKillingQuill = card("Mari, the Killing Quill") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Vampire Assassin"
    power = 3
    toughness = 2
    oracleText = "Whenever a creature an opponent controls dies, exile it with a hit counter on it.\n" +
        "Assassins, Mercenaries, and Rogues you control have deathtouch and \"Whenever this creature deals " +
        "combat damage to a player, you may remove a hit counter from a card that player owns in exile. If " +
        "you do, draw a card and create two Treasure tokens.\""

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).dies()
        effect = Effects.Exile(EffectTarget.TriggeringEntity, fromZone = Zone.GRAVEYARD, addCounterType = CounterType.HIT)
    }

    val guild = GroupFilter((
        GameObjectFilter.Creature.withSubtype("Assassin") or GameObjectFilter.Creature.withSubtype("Mercenary") or
            GameObjectFilter.Creature.withSubtype("Rogue")
    ).youControl())

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH, guild)
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
                effect = Effects.Pipeline {
                    val marked = gather(Zone.EXILE, Player.TriggeringPlayer, GameObjectFilter.Any.withCounter(CounterType.HIT))
                    val chosen = chooseUpTo(1, marked, prompt = "You may remove a hit counter from an exiled card")
                    ifNotEmpty(chosen) {
                        run(Effects.IfYouDo(
                            Effects.RemoveCounters(CounterType.HIT, 1, chosen.asTarget),
                            Effects.DrawCards(1) then Effects.CreateTreasure(2),
                            successCriterion = SuccessCriterion.CountersRemoved
                        ))
                    }
                }
            ),
            filter = guild
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Rob Rey"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce26ccff-91dc-4564-8b5d-d9adf1c55821.jpg?1783923344"
    }
}
