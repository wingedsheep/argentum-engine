package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurseOfFoolsWisdom = card("Curse of Fool's Wisdom") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever enchanted player draws a card, they lose 2 life and you gain 2 life.\n" +
        "Madness {3}{B} (If you discard this card, discard it into exile. When you do, cast it for its " +
        "madness cost or put it into your graveyard.)"

    auraTarget = Targets.Player

    keywordAbility(KeywordAbility.madness("{3}{B}"))

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).draws()
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.TriggeringPlayer)) then Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b77ded4-a8af-4065-8c4a-fd76e7cdcc59.jpg?1783932810"
        ruling("2019-08-23", "Once the enchanted player has drawn one or more cards, they'll still lose life (and you'll still gain life) even if Curse of Fool's Wisdom leaves the battlefield before its triggered ability resolves.")
        ruling("2019-08-23", "If you become enchanted by your own Curse of Fool's Wisdom, you'll lose 2 life and gain 2 life whenever you draw a card. You won't lose the game if your life total is 0 or less between those events.")
        ruling("2022-12-08", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a madness cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
        ruling("2022-12-08", "A card with madness that's discarded counts as having been discarded even though it's put into exile rather than a graveyard. If it was discarded to pay a cost, that cost is still paid. Abilities that trigger when a card is discarded will still trigger.")
        ruling("2022-12-08", "Madness works independently of why you're discarding the card. You could discard it to pay a cost, because a spell or ability tells you to, or because you have too many cards in your hand during your cleanup step. You can't discard a card with madness just because you want to, though.")
        ruling("2022-12-08", "If you discard a card with madness while a spell or ability is resolving, it moves immediately to exile. Continue resolving that spell or ability, noting that the card you discarded is not in your graveyard at this time. Its madness triggered ability will be placed onto the stack once that spell or ability has completely resolved.")
        ruling("2022-12-08", "Cards are discarded in a Magic game only from a player's hand. Effects that put cards into a player's graveyard from anywhere else do not cause those cards to be discarded.")
        ruling("2022-12-08", "A spell cast for its madness cost is put onto the stack like any other spell. It can be countered, copied, and so on. As it resolves, it's put onto the battlefield if it's a permanent card or into its owner's graveyard if it's an instant or sorcery card.")
        ruling("2022-12-08", "If you discard a card with madness to pay the cost of a spell or activated ability, that card's madness triggered ability (and the spell that card becomes, if you choose to cast it) will resolve before the spell or ability the discard paid for.")
        ruling("2022-12-08", "Casting a spell with madness ignores the timing rules based on the card's card type. For example, you can cast a sorcery with madness if you discard it during an opponent's turn.")
        ruling("2022-12-08", "If you choose not to cast a card with madness when the madness triggered ability resolves, it's put into your graveyard. Madness doesn't give you another chance to cast it later.")
    }
}
