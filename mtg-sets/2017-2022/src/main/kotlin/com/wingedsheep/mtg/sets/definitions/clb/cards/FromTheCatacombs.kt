package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FromTheCatacombs = card("From the Catacombs") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Put target creature card from a graveyard onto the battlefield under your control with a corpse " +
        "counter on it. You take the initiative. If that creature would leave the battlefield, exile it " +
        "instead of putting it anywhere else.\n" +
        "Escape—{3}{B}{B}, Exile five other cards from your graveyard. (You may cast this card from your " +
        "graveyard for its escape cost.)"

    spell {
        val t = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.Move(
            t, Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller, fromZone = Zone.GRAVEYARD, addCounterType = CounterType.CORPSE
        ) then Effects.TakeTheInitiative() then Effects.GrantExileOnLeave(t)
    }

    keywordAbility(KeywordAbility.escape("{3}{B}{B}", Costs.additional.ExileOtherCards(5)))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "623"
        artist = "Ben Wootten"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1df4c09f-0140-4b7c-85f8-c3d9e5b91638.jpg?1783922534"
        ruling("2022-06-10", "The initiative is a designation a player can have. A player with the initiative designation is said to “have the initiative.” The initiative carries two inherent rules. First, whenever a player takes the initiative, and at the beginning of the upkeep of the player with the initiative, that player ventures into Undercity. Second, whenever one or more creatures a player controls deal combat damage to the player who has the initiative, the first player takes the initiative. Also, some abilities will refer to having the initiative and provide other benefits.")
        ruling("2022-06-10", "Only one player can have the initiative at a time. As one player takes the initiative, any other player that had the initiative ceases to have it.")
        ruling("2022-06-10", "A player who currently has the initiative may take the initiative again. This causes that player to venture into Undercity again, but does not cause them to have multiple initiative designations.")
        ruling("2022-06-10", "If you’re already in a dungeon when instructed to venture into Undercity, you move to the next room of that dungeon. If you are already in the last room, you will complete that dungeon and start Undercity. This is true whether you’re already in Undercity or any other dungeon.")
        ruling("2022-06-10", "There is no initiative in a game until an effect instructs a player to take the initiative. Once a player is instructed to do this, they have the initiative until another player takes the initiative.")
        ruling("2022-06-10", "If you cast a spell with its escape permission, you can't choose to apply any other alternative costs or to cast it without paying its mana cost. If it has any additional costs, you must pay those.")
        ruling("2022-06-10", "Similarly, when instructed to venture into Undercity, you can’t start a dungeon that isn’t Undercity.")
        ruling("2022-06-10", "The corpse counter is only to help remind you which creatures will be exiled if they would leave the battlefield. If you somehow remove a corpse counter from a creature that was put onto the battlefield this way, the replacement effect that will exile it continues to apply. Similarly, moving the corpse counter onto another creature has no effect on that creature; the replacement effect will continue to apply to the original creature.")
        ruling("2022-06-10", "Escape's permission doesn't change when you may cast the spell from your graveyard.")
        ruling("2022-06-10", "You cannot venture into Undercity unless instructed to do so, either because you have the initiative at the beginning of your upkeep or because you take the initiative. Notably, if you aren’t in a dungeon and an effect instructs you to venture into the dungeon (not venture into Undercity), you can’t start Undercity.")
        ruling("2022-06-10", "Once you begin casting a spell with escape, it immediately moves to the stack. Players can't take any other actions until you're done casting the spell.")
        ruling("2022-06-10", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an escape cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was and no matter whether an alternative cost was paid.")
        ruling("2022-06-10", "If the player with the initiative leaves the game, the active player takes the initiative at the same time that player leaves the game. If the active player is leaving the game or if there is no active player, the next player in turn order takes the initiative.")
        ruling("2022-06-10", "If you aren’t in a dungeon when instructed to venture into Undercity, you will put Undercity into the command zone and move your venture marker to Secret Entrance (the first room).")
        ruling("2022-06-10", "After From the Catacombs resolves, it returns to your graveyard. From there, you can use the escape ability to cast it again. Of course, you'll need five more cards to exile.")
        ruling("2022-06-10", "If a card with escape is put into your graveyard during your turn, you'll be able to cast it right away if it's legal to do so, before an opponent can take any actions.")
        ruling("2022-06-10", "In a Two-Headed Giant game, if both players on a team deal combat damage to the player that has the initiative at the same time, the player with the initiative will choose the order of the triggered abilities. Then, as those abilities resolve, one team member takes the initiative (and ventures into Undercity) and then the other team member does the same. The last player to take the initiative keeps it until the initiative changes again.")
        ruling("2022-06-10", "If a card has multiple abilities giving you permission to cast it, such as two escape abilities or an escape ability and a flashback ability, you choose which one to apply. The others have no effect.")
    }
}
