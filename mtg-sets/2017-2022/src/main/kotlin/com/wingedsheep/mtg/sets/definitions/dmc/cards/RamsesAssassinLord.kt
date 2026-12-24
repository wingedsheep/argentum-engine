package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val RamsesAssassinLord = card("Ramses, Assassin Lord") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Assassin"
    power = 4
    toughness = 4
    oracleText = "Deathtouch\n" +
        "Other Assassins you control get +1/+1.\n" +
        "Whenever a player loses the game, if they were attacked this turn by an Assassin you controlled, " +
        "you win the game."

    keywords(Keyword.DEATHTOUCH)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Assassin"), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.losesGame()
        interveningIf = Conditions.PlayerAttackedPlayerThisTurn(
            Player.You, Player.TriggeringPlayer, GameObjectFilter.Creature.withSubtype("Assassin")
        )
        effect = Effects.WinGame()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Manuel Castañón"
        flavorText = "\"Why butcher an army when you can slash a single throat for the same result?\""
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e5f168c-4f56-4d06-bef1-db10fdfbe657.jpg?1783921463"
        ruling("2022-09-09", "For the last ability to trigger, an Assassin you controlled must have attacked the player. Attacking a planeswalker the player controls won’t count.")
        ruling("2022-09-09", "Similarly, if an Assassin enters the battlefield under your control attacking a player, that creature didn’t “attack” and won’t cause this ability to trigger.")
        ruling("2022-09-09", "As long as that player was attacked this turn by an Assassin you controlled, Ramses, Assassin Lord’s last ability triggers when that player loses the game for any reason, not just due to combat damage. This is true even if the Assassin is no longer on the battlefield, no longer under your control, or no longer an Assassin at the time that player loses the game.")
        ruling("2022-09-09", "If you attack an opponent with a non-Assassin creature and that creature becomes an Assassin after attackers were declared, that player was not “attacked” this turn by an Assassin you controlled.")
    }
}
