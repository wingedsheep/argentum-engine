package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.JoinAttackOf
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * War's Toll — Dissension #77
 * {3}{R} · Enchantment
 *
 * Whenever an opponent taps a land for mana, tap all lands that player controls.
 * If a creature an opponent controls attacks, all creatures that opponent controls attack if able.
 */
val WarsToll = card("War's Toll") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent taps a land for mana, tap all lands that player controls.\n" +
        "If a creature an opponent controls attacks, all creatures that opponent controls attack if able."

    triggeredAbility {
        trigger = Triggers.anOpponent.tapsLandForMana()
        effect = Effects.Pipeline {
            val lands = gather(GameObjectFilter.Land, player = Player.TriggeringPlayer)
            run(Effects.TapCollection(lands))
        }
        description = "Whenever an opponent taps a land for mana, tap all lands that player controls."
    }

    staticAbility {
        ability = MustAttack(
            GroupFilter(GameObjectFilter.Creature.opponentControls()),
            joins = JoinAttackOf.MemberWithSameController
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Dana Knutson"
        flavorText = "Razia, archangel of war, demands total commitment."
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de5f6c39-55eb-4d8d-83cf-94652b07bc46.jpg?1783943416"
        ruling(
            "2006-05-01",
            "Your opponent can tap lands for mana in response to the triggered ability. The effect won't prevent " +
                "your opponent from casting spells or activating abilities, but it will make it difficult for that " +
                "player to cast other spells or activate abilities later in the turn because unspent mana is lost " +
                "at the end of each step."
        )
    }
}
