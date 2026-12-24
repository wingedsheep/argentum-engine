package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SkipExtraTurns
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val GerrardsHourglassPendant = card("Gerrard's Hourglass Pendant") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Legendary Artifact"
    oracleText = "Flash\n" +
        "If a player would begin an extra turn, that player skips that turn instead.\n" +
        "{4}, {T}, Exile Gerrard's Hourglass Pendant: Return to the battlefield tapped all artifact, " +
        "creature, enchantment, and land cards in your graveyard that were put there from the battlefield " +
        "this turn."

    keywords(Keyword.FLASH)

    replacementEffect(SkipExtraTurns(EventPattern.ExtraTurnEvent(Player.Each)))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap, Costs.ExileSelf)
        effect = Effects.Pipeline {
            val types = GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Enchantment or GameObjectFilter.Land
            val fallen = gather(CardSource.FromZone(
                Zone.GRAVEYARD, filter = types.putIntoGraveyardFromBattlefieldThisTurn()
            ))
            move(fallen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.Tapped))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Sam Burley"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/580ca958-4df7-4f42-b497-d412d286bd4e.jpg?1783921470"
        ruling("2022-09-09", "Extra turns can still be created while Gerrard’s Hourglass Pendant is on the battlefield. They’re not skipped until they would begin, so if Gerrard’s Hourglass Pendant leaves the battlefield before that happens, the extra turns will be unaffected.")
        ruling("2022-09-09", "You choose what an Aura card put onto the battlefield this way will enchant. You can’t choose any permanent cards entering the battlefield at the same time as that Aura. If there’s nothing legal for the Aura to enchant, it stays in the graveyard.")
        ruling("2022-09-09", "An “extra turn” is any turn created by a spell or ability. Notably, it doesn’t include additional turns taken in tournaments after time expires for a round.")
        ruling("2022-09-09", "Permanent cards that were put into your graveyard from anywhere else, such as a card that was discarded, stay in the graveyard. Permanent cards that you gained control of and went to another player’s graveyard from the battlefield will likewise stay in the graveyard.")
        ruling("2022-09-09", "Permanent spells that were countered earlier in the turn never entered the battlefield, so they won’t return to the battlefield because of the last ability.")
    }
}
