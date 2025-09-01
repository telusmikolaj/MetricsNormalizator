package com.telus.parser;


import com.telus.model.Provider;

interface ParserRegistry {

  ProviderParser get(Provider provider);
}