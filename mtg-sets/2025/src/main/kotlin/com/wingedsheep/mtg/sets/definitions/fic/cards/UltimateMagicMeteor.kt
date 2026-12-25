package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val UltimateMagicMeteor = card("Ultimate Magic: Meteor") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Ultimate Magic: Meteor deals 7 damage to each creature. If this spell was cast from exile, for " +
        "each opponent, choose an artifact or land that player controls. Destroy the chosen permanents.\n" +
        "Foretell {5}{R} (During your turn, you may pay {2} and exile this card from your hand face down. " +
        "Cast it on a later turn for its foretell cost.)"

    spell {
        effect = Patterns.Group.dealDamageToAll(7, GroupFilter.AllCreatures) then
            Effects.If(Conditions.WasCastFromZone(Zone.EXILE), Effects.Pipeline {
            val choices = collectFrom(Player.EachOpponent) {
                val options = gather(GameObjectFilter.Artifact or GameObjectFilter.Land, Player.You)
                chooseExactly(1, options, chooser = Chooser.SourceController, prompt = "Choose an artifact or land", useTargetingUI = true)
            }
            destroy(choices)
        })
    }

    keywordAbility(KeywordAbility.foretell("{5}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Ashley Mackenzie"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5b0f0fd-574a-4ae7-ab55-b815112d6b3a.jpg?1783906353"
        ruling("2025-06-06", "If you're casting a foretold card from exile for its foretell cost, you can't choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2025-06-06", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player's turn. In most cases, if you foretell a card that isn't an instant, you'll have to wait until your next turn to cast it.")
        ruling("2025-06-06", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you're taking the action, no other player can respond by trying to remove the card from your hand.")
    }
}
