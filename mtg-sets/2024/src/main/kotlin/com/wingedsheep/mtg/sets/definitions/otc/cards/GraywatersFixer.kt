package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encoreAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GraywatersFixer = card("Graywater's Fixer") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Lizard Mercenary"
    power = 4
    toughness = 4
    oracleText = "Each outlaw creature card in your graveyard has encore {X}, where X is its mana value. (Exile it " +
        "and pay its encore cost: For each opponent, create a token copy that attacks that opponent this " +
        "turn if able. They gain haste. Sacrifice them at the beginning of the next end step. Activate " +
        "only as a sorcery.)"

    staticAbility {
        ability = GrantActivatedAbility(
            ability = encoreAbility(useManaValue = true),
            filter = GroupFilter(GameObjectFilter.Creature.withAnyOfSubtypes(Subtype.OUTLAW_TYPES).ownedByYou()),
            recipientZone = Zone.GRAVEYARD
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Caio Monteiro"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/958cef68-8417-40c1-8943-c816a3c8a2fd.jpg?1783911961"
        ruling("2024-04-12", "Each token must attack the appropriate player if able.")
        ruling("2024-04-12", "Exiling the card with encore is a cost to activate the ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2024-04-12", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
        ruling("2024-04-12", "If an ability refers to an outlaw or whether a player controls an outlaw, it's referring only to permanents with one or more of the creature types specified above. Notably, it's not referring to any spell or card not on the battlefield. However, other abilities may refer to an \"outlaw spell\" or \"outlaw card\" in a zone other than the battlefield. Those abilities refer to spells and cards with one or more of the specified creature types.")
        ruling("2024-04-12", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2024-04-12", "Graywater's Fixer itself doesn't have encore. Its ability applies only while it's on the battlefield.")
        ruling("2024-04-12", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2024-04-12", "A card, spell, or permanent is an outlaw if it has the Assassin, Mercenary, Pirate, Rogue, or Warlock creature type. It doesn't matter if it has more than one of those creature types; as long as it has at least one, it's an outlaw.")
        ruling("2024-04-12", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2024-04-12", "If the mana cost of a card in your graveyard includes {X}, X is 0 for the purpose of determining its mana value.")
        ruling("2024-04-12", "Opponents who have left the game aren't counted when determining how many tokens to create.")
        ruling("2024-04-12", "Outlaw is not a creature type. If an effect asks you to choose a creature type, you can't choose outlaw.")
    }
}
