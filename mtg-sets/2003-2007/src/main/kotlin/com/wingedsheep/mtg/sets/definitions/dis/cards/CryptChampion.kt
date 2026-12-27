package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CryptChampion = card("Crypt Champion") {
    manaCost = "{3}{B}"
    colorIdentity = "BR"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 2
    oracleText = "Double strike\n" +
        "When this creature enters, each player puts a creature card with mana value 3 or less from their " +
        "graveyard onto the battlefield.\n" +
        "When this creature enters, sacrifice it unless {R} was spent to cast it."

    keywords(Keyword.DOUBLE_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.ActivePlayerFirst) {
                chooseExactly(
                    1,
                    gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature.manaValueAtMost(3)),
                    prompt = "Choose a creature card with mana value 3 or less to put onto the battlefield"
                )
            }
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.Not(Conditions.ManaSpentToCastIncludes(requiredRed = 1))
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed424a46-8bac-4a3c-a6e6-87d02a20b292.jpg?1783943431"
        ruling(
            "2006-05-01",
            "The first triggered ability isn't targeted, so the creature cards aren't chosen until the ability " +
                "resolves. Each player chooses which creature card from their own graveyard to return. If a player " +
                "doesn't have an applicable creature card, that player does nothing. If a player does have any " +
                "applicable cards, that player must return one to the battlefield."
        )
        ruling(
            "2006-05-01",
            "If this enters in a way other than announcing it as a spell, then the appropriate mana can't have " +
                "been paid, and you'll have to sacrifice it."
        )
    }
}
