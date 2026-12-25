package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KangeesLieutenant = card("Kangee's Lieutenant") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird Soldier"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever this creature attacks, attacking creatures with flying get +1/+1 until end of turn.\n" +
        "Encore {5}{W} ({5}{W}, Exile this card from your graveyard: For each opponent, create a token " +
        "copy that attacks that opponent this turn if able. They gain haste. Sacrifice them at the " +
        "beginning of the next end step. Activate only as a sorcery.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.modifyStatsForAll(1, 1, GroupFilter(GameObjectFilter.Creature.attacking().withKeyword(Keyword.FLYING)))
    }

    encore("{5}{W}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Randy Vargas"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0f431b3-6f4e-40a5-b9d1-f2c67b70544d.jpg?1783928882"
        ruling("2020-11-10", "Each token must attack the appropriate player if able.")
        ruling("2020-11-10", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2020-11-10", "Opponents who have left the game aren't counted when determining how many tokens to create.")
        ruling("2020-11-10", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2020-11-10", "Exiling the card with encore is a cost to activate the ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2020-11-10", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2020-11-10", "Only attacking creatures that have flying as Kangee's Lieutenant's second ability resolves will get +1/+1. Giving a creature flying or making it lose flying after that point won't change that bonus, if any.")
        ruling("2023-07-28", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
    }
}
